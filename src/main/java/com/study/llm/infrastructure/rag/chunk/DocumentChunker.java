
package com.study.llm.infrastructure.rag.chunk;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import com.study.llm.configuration.ChunkerConfiguration;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.chunk.model.TextSegment;
import com.study.llm.infrastructure.rag.chunk.util.CountTokenUtil;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DocumentChunker {

    private final ChunkerConfiguration configuration;
    private final CountTokenUtil countTokenUtil;
    private final List<ContentSplit> splitStrategies;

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
     * @param section  seção do documento que será processada
     * @param metadata metadados associados ao documento original
     * @return lista de chunks gerados em ordem sequencial
     */
    public List<DocumentChunk> chunk(
            DocumentSection section,
            DocumentMetadata metadata) {
        String content = section.content();

        int tokenCount = countTokenUtil.countTokens(content);

        if (tokenCount <= configuration.getMaxTokens()) {
            return List.of(
                    new DocumentChunk(content, metadata, section, 0));
        }

        List<TextSegment> segments = splitIntoSegments(content);
        List<DocumentChunk> chunks = new ArrayList<>();

        StringBuilder currentChunk = new StringBuilder();

        for (TextSegment segment : segments) {

            String candidate = currentChunk.isEmpty()
                    ? segment.content()
                    : currentChunk + segment.separatorBefore() + segment.content();

            if (countTokenUtil.countTokens(candidate) <= configuration.getMaxTokens()) {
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
                                chunks.size()));
            }

            String overlap = extractOverlap(currentChunk.toString());

            String nextChunk = overlap.isEmpty()
                    ? segment.content()
                    : overlap + segment.separatorBefore() + segment.content();

            // Ajusta o overlap caso a combinação ultrapasse o limite.
            while (!overlap.isEmpty()
                    && countTokenUtil.countTokens(nextChunk) > configuration.getMaxTokens()) {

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
                            chunks.size()));
        }

        return chunks;
    }

    /**
     * Executa as estratégias de divisão em ordem de prioridade.
     *
     * Cada estratégia recebe os segmentos produzidos pela anterior,
     * podendo dividi-los novamente quando necessário.
     *
     * @param content conteúdo integral da seção
     * @return segmentos resultantes do processamento das estratégias
     */
    private List<TextSegment> splitIntoSegments(String content) {
        List<TextSegment> segments = List.of(
                new TextSegment(content, ""));

        for (ContentSplit strategy : splitStrategies) {
            segments = segments.stream()
                    .flatMap(segment -> strategy.split(segment).stream())
                    .toList();
        }

        return segments;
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

            if (countTokenUtil.countTokens(candidate) > configuration.getOverlapTokens()) {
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

}
