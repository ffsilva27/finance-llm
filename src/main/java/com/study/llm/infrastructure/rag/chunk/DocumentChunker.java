
package com.study.llm.infrastructure.rag.chunk;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;

import dev.langchain4j.model.embedding.onnx.HuggingFaceTokenCountEstimator;

@Component
public class DocumentChunker {

    private static final int MAX_TOKENS = 450;
    private static final int OVERLAP_TOKENS = 75;

    /*
     * Reservamos espaço para o overlap.
     * Assim, uma unidade de texto nunca ultrapassa
     * o espaço disponível para entrar no próximo chunk.
     */
    private static final int MAX_SEGMENT_TOKENS =
        MAX_TOKENS - OVERLAP_TOKENS;

    private final HuggingFaceTokenCountEstimator tokenCountEstimator;

    public DocumentChunker(
            HuggingFaceTokenCountEstimator tokenCountEstimator
    ) {
        this.tokenCountEstimator = tokenCountEstimator;
    }

    /**
     * Divide uma seção de documento em chunks respeitando o limite de tokens.
     *
     * Se o conteúdo possuir até MAX_TOKENS, ele será mantido integralmente
     * em um único chunk.
     *
     * Caso ultrapasse esse limite, o conteúdo será dividido em segmentos
     * menores, priorizando limites naturais do texto: parágrafos, frases
     * e, quando necessário, palavras.
     *
     * Durante a criação dos chunks, aplica-se um overlap com o final do
     * chunk anterior para preservar o contexto entre as divisões.
     *
     * Todos os chunks mantêm os metadados e a referência à seção original.
     * O índice identifica a posição do chunk dentro da seção.
     *
     * @param section seção do documento que será processada
     * @param metadata metadados associados ao documento original
     * @return lista de chunks gerados em ordem sequencial
     */
    public List<DocumentChunk> chunk(
            DocumentSection section,
            DocumentMetadata metadata
    ) {
        String content = section.content();

        int tokenCount = countTokens(content);

        if (tokenCount <= MAX_TOKENS) {
            return List.of(
                new DocumentChunk(content, metadata, section, 0)
            );
        }

        List<TextSegment> segments = splitIntoSegments(content);
        List<DocumentChunk> chunks = new ArrayList<>();

        StringBuilder currentChunk = new StringBuilder();

        for (TextSegment segment : segments) {

            String candidate = currentChunk.isEmpty()
                ? segment.content()
                : currentChunk + segment.separatorBefore() + segment.content();

            if (countTokens(candidate) <= MAX_TOKENS) {
                currentChunk.setLength(0);
                currentChunk.append(candidate);
                continue;
            }

            if (!currentChunk.isEmpty()) {
                chunks.add(
                    new DocumentChunk(
                        currentChunk.toString(),
                        metadata,
                        section,
                        chunks.size()
                    )
                );
            }

            String overlap = extractOverlap(currentChunk.toString());

            String nextChunk = overlap.isEmpty()
                ? segment.content()
                : overlap + segment.separatorBefore() + segment.content();

            // Ajusta o overlap caso a combinação ultrapasse o limite.
            while (!overlap.isEmpty()
                    && countTokens(nextChunk) > MAX_TOKENS) {

                overlap = removeFirstWord(overlap);

                nextChunk = overlap.isEmpty()
                    ? segment.content()
                    : overlap + segment.separatorBefore() + segment.content();
            }

            currentChunk.setLength(0);
            currentChunk.append(nextChunk);
        }

        if (!currentChunk.isEmpty()) {
            chunks.add(
                new DocumentChunk(
                    currentChunk.toString(),
                    metadata,
                    section,
                    chunks.size()
                )
            );
        }

        return chunks;
    }

    /**
     * Divide o conteúdo em segmentos, priorizando a preservação dos parágrafos.
     *
     * Cada parágrafo que respeitar MAX_SEGMENT_TOKENS será mantido inteiro.
     * Parágrafos maiores serão encaminhados para uma divisão mais granular,
     * realizada pelo método splitParagraph().
     *
     * O separador entre parágrafos é preservado por meio de dois caracteres
     * de quebra de linha, permitindo reconstruir a organização original
     * do texto durante a montagem dos chunks.
     *
     * @param content conteúdo integral da seção
     * @return lista de segmentos de texto com seus respectivos separadores
     */
    private List<TextSegment> splitIntoSegments(String content) {
        List<TextSegment> segments = new ArrayList<>();

        String[] paragraphs = content.split("\\R\\s*\\R");

        for (int i = 0; i < paragraphs.length; i++) {
            String paragraph = paragraphs[i].trim();

            if (paragraph.isBlank()) {
                continue;
            }

            String separator = segments.isEmpty() ? "" : "\n\n";

            if (countTokens(paragraph) <= MAX_SEGMENT_TOKENS) {
                segments.add(new TextSegment(paragraph, separator));
                continue;
            }

            splitParagraph(paragraph, separator, segments);
        }

        return segments;
    }

    /**
     * Divide um parágrafo em frases, preservando sempre que possível
     * a estrutura natural do texto.
     *
     * A identificação das frases considera pontuação final como ponto,
     * exclamação e interrogação.
     *
     * Frases que respeitam MAX_SEGMENT_TOKENS são mantidas inteiras.
     * Frases maiores são encaminhadas para splitByWords().
     *
     * @param paragraph parágrafo que será dividido
     * @param initialSeparator separador que deve anteceder o primeiro segmento
     * @param segments lista compartilhada que recebe os segmentos gerados
     */
    private void splitParagraph(
            String paragraph,
            String initialSeparator,
            List<TextSegment> segments
    ) {
        String[] sentences = paragraph.split("(?<=[.!?])\\s+");

        String separator = initialSeparator;

        for (String sentence : sentences) {
            sentence = sentence.trim();

            if (sentence.isBlank()) {
                continue;
            }

            if (countTokens(sentence) <= MAX_SEGMENT_TOKENS) {
                segments.add(new TextSegment(sentence, separator));
            } else {
                splitByWords(sentence, separator, segments);
            }

            separator = " ";
        }
    }

    /**
     * Divide uma frase em segmentos menores utilizando espaços entre palavras.
     *
     * Esse é o último nível de divisão, utilizado quando uma frase ultrapassa
     * o limite de tokens permitido para um segmento.
     *
     * As palavras são adicionadas progressivamente ao segmento atual.
     * Quando a inclusão de uma nova palavra ultrapassa MAX_SEGMENT_TOKENS,
     * o segmento atual é armazenado e um novo é iniciado.
     *
     * @param text frase que será dividida
     * @param initialSeparator separador que deve anteceder o primeiro segmento
     * @param segments lista compartilhada que recebe os segmentos gerados
     */
    private void splitByWords(
            String text,
            String initialSeparator,
            List<TextSegment> segments
    ) {
        StringBuilder current = new StringBuilder();
        String separator = initialSeparator;

        for (String word : text.split("\\s+")) {
            String candidate = current.isEmpty()
                ? word
                : current + " " + word;

            if (countTokens(candidate) <= MAX_SEGMENT_TOKENS) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }

            if (!current.isEmpty()) {
                segments.add(new TextSegment(current.toString(), separator));
                separator = " ";
            }

            current.setLength(0);
            current.append(word);
        }

        if (!current.isEmpty()) {
            segments.add(new TextSegment(current.toString(), separator));
        }
    }

    /**
     * Extrai as palavras finais de um chunk para reutilizá-las no próximo.
     *
     * A extração começa pelo final do texto e retrocede palavra por palavra,
     * acumulando o maior trecho possível sem ultrapassar OVERLAP_TOKENS.
     *
     * O objetivo é preservar parte do contexto anterior quando o documento
     * é dividido em chunks independentes.
     *
     * @param text conteúdo do chunk anterior
     * @return trecho final do texto limitado pela quantidade de tokens de overlap
     */
    private String extractOverlap(String text) {
        if (text.isBlank()) {
            return "";
        }

        String[] words = text.trim().split("\\s+");
        StringBuilder overlap = new StringBuilder();

        for (int i = words.length - 1; i >= 0; i--) {
            String candidate = overlap.isEmpty()
                ? words[i]
                : words[i] + " " + overlap;

            if (countTokens(candidate) > OVERLAP_TOKENS) {
                break;
            }

            overlap.setLength(0);
            overlap.append(candidate);
        }

        return overlap.toString();
    }

    private String removeFirstWord(String text) {
        int firstSpace = text.indexOf(' ');

        return firstSpace < 0 ? "" : text.substring(firstSpace + 1);
    }

    private int countTokens(String text) {
        return tokenCountEstimator.estimateTokenCountInText(text);
    }

    private record TextSegment(
        String content,
        String separatorBefore
    ) {
    }
}
