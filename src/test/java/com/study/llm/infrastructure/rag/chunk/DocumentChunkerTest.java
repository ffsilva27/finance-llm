
package com.study.llm.infrastructure.rag.chunk;

import com.study.llm.configuration.ChunkerConfiguration;
import com.study.llm.infrastructure.rag.chunk.implement.ParagraphSplitStrategy;
import com.study.llm.infrastructure.rag.chunk.implement.SentenceSplitStrategy;
import com.study.llm.infrastructure.rag.chunk.implement.WordSplitStrategy;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.chunk.util.CountTokenUtil;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import dev.langchain4j.model.embedding.onnx.HuggingFaceTokenCountEstimator;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class DocumentChunkerTest {

    private ChunkerConfiguration configuration;
    private DocumentChunker chunker;
    private CountTokenUtil countTokenUtil;

    @BeforeEach
    public void setup() {
        this.configuration = new ChunkerConfiguration();

        ReflectionTestUtils.setField(configuration, "maxTokens", 450);
        ReflectionTestUtils.setField(configuration, "overlapTokens", 75);
        configuration.init();

        var estimator = new HuggingFaceTokenCountEstimator(
                Path.of("models/multilingual-e5-small/tokenizer.json"));

        countTokenUtil = new CountTokenUtil(estimator);

        this.chunker = new DocumentChunker(
                configuration,
                countTokenUtil,
                List.of(
                        new ParagraphSplitStrategy(configuration, countTokenUtil),
                        new SentenceSplitStrategy(configuration, countTokenUtil),
                        new WordSplitStrategy(configuration, countTokenUtil)));
    }

    @Test
    void shouldReturnSingleChunkWhenContentIsBelowMaxTokens() {
        var content = "Conteúdo de teste para validar a criação de um único chunk.";
        var section = new DocumentSection("Teste", content, 0);
        var metadata = new DocumentMetadata(
                "Documento de teste",
                "Fonte de teste",
                "https://example.com");

        List<DocumentChunk> chunks = chunker.chunk(section, metadata);

        assertEquals(1, chunks.size());

        var chunk = chunks.getFirst();

        assertEquals(content, chunk.content());
        assertSame(metadata, chunk.metadata());
        assertSame(section, chunk.section());
        assertEquals(0, chunk.index());
    }

    @Test
    void shouldSplitContentWhenItExceedsMaxTokens() {
        var content = "Este é um conteúdo utilizado para testar a divisão de documentos. "
                .repeat(100);

        var section = new DocumentSection("Teste", content, 0);
        var metadata = new DocumentMetadata(
                "Documento de teste",
                "Fonte de teste",
                "https://example.com");

        List<DocumentChunk> chunks = chunker.chunk(section, metadata);

        assertTrue(chunks.size() > 1);

        assertTrue(chunks.stream()
                .allMatch(chunk -> countTokens(chunk.content()) <= 450));

        for (int i = 0; i < chunks.size(); i++) {
            var chunk = chunks.get(i);

            assertEquals(i, chunk.index());
            assertSame(metadata, chunk.metadata());
            assertSame(section, chunk.section());
        }
    }

    @Test
    void shouldApplyOverlapBetweenConsecutiveChunks() {
        var content = IntStream.range(0, 1000)
                .mapToObj(i -> "marcador" + i)
                .collect(Collectors.joining(" "));

        var section = new DocumentSection("Teste", content, 0);
        var metadata = new DocumentMetadata(
                "Documento de teste",
                "Fonte de teste",
                "https://example.com");

        List<DocumentChunk> chunks = chunker.chunk(section, metadata);

        assertTrue(chunks.size() > 1);

        for (int i = 0; i < chunks.size() - 1; i++) {
            var previousChunk = chunks.get(i).content();
            var nextChunk = chunks.get(i + 1).content();

            var overlap = findOverlap(previousChunk, nextChunk);

            assertFalse(overlap.isBlank(),
                    "O chunk seguinte deveria reaproveitar o final do chunk anterior.");

            assertTrue(countTokens(overlap) <= 75,
                    "O overlap não deveria ultrapassar 75 tokens.");
        }

        assertTrue(chunks.stream()
                .allMatch(chunk -> countTokens(chunk.content()) <= 450));
    }

    private String findOverlap(String previousContent, String nextContent) {
        String[] previousWords = previousContent.trim().split("\\s+");
        String[] nextWords = nextContent.trim().split("\\s+");

        int maxLength = Math.min(previousWords.length, nextWords.length);

        for (int length = maxLength; length > 0; length--) {
            String suffix = String.join(" ",
                    Arrays.copyOfRange(
                            previousWords,
                            previousWords.length - length,
                            previousWords.length));

            String prefix = String.join(" ",
                    Arrays.copyOfRange(nextWords, 0, length));

            if (suffix.equals(prefix)) {
                return prefix;
            }
        }

        return "";
    }

    private int countTokens(String content) {
        return countTokenUtil.countTokens(content);
    }
}
