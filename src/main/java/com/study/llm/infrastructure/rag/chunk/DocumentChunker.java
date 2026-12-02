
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
     * Splits the content into segments. Try to keep full paragraph, if is large than the limit (375), split by sentences, if the sentence is large than the limit, split by words.
     * 
     * @param content the content to split
     * @return the list of segments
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
     * Splits the paragraph into sentences. If the sentence is large than the limit, split by words.
     * 
     * @param paragraph the paragraph to split
     * @param initialSeparator the initial separator
     * @param segments the list of segments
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
     * Splits the text into words.
     * 
     * @param text the text to split
     * @param initialSeparator the initial separator
     * @param segments the list of segments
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
