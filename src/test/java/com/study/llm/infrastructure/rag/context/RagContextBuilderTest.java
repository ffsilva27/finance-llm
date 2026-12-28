
package com.study.llm.infrastructure.rag.context;

import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RagContextBuilderTest {

    private final RagContextBuilder builder = new RagContextBuilder();

    @Test
    void shouldBuildContextWithSingleChunk() {
        var metadata = new DocumentMetadata(
                "Responsabilidades da B3",
                "B3",
                "https://example.com");

        var chunk = new DocumentChunk(
                "A B3 administra ambientes de negociação.",
                metadata,
                null,
                0);

        String result = builder.buildContext(
                List.of(new EmbeddedChunk(chunk, null)));

        assertEquals("""
                CONTEXTO DOCUMENTAL

                Fonte: B3
                Documento: Responsabilidades da B3
                A B3 administra ambientes de negociação.

                ---""", result);
    }

    @Test
    void shouldPreserveOrderWhenBuildingContextWithMultipleChunks() {
        var firstChunk = createChunk("Primeiro conteúdo", "B3", "Documento 1");
        var secondChunk = createChunk("Segundo conteúdo", "CVM", "Documento 2");

        String result = builder.buildContext(List.of(
                new EmbeddedChunk(firstChunk, null),
                new EmbeddedChunk(secondChunk, null)));

        assertTrue(result.indexOf("Primeiro conteúdo") < result.indexOf("Segundo conteúdo"));

        assertTrue(result.contains("Fonte: B3"));
        assertTrue(result.contains("Fonte: CVM"));
    }

    @Test
    void shouldReturnEmptyStringWhenChunksAreNullOrEmpty() {
        assertEquals("", builder.buildContext(null));
        assertEquals("", builder.buildContext(List.of()));
    }

    @Test
    void shouldBuildContextWithoutMissingMetadata() {
        var metadata = new DocumentMetadata(null, null, null);

        var chunkWithoutMetadataValues = new DocumentChunk(
                "Conteúdo sem metadados.",
                metadata,
                null,
                0);

        var chunkWithoutMetadata = new DocumentChunk(
                "Conteúdo com metadados ausentes.",
                null,
                null,
                1);

        String result = builder.buildContext(List.of(
                new EmbeddedChunk(chunkWithoutMetadataValues, null),
                new EmbeddedChunk(chunkWithoutMetadata, null)));

        assertTrue(result.contains("Conteúdo sem metadados."));
        assertTrue(result.contains("Conteúdo com metadados ausentes."));
        assertFalse(result.contains("Fonte: null"));
        assertFalse(result.contains("Documento: null"));
    }

    private DocumentChunk createChunk(
            String content,
            String source,
            String title) {
        var metadata = new DocumentMetadata(title, source, null);
        return new DocumentChunk(content, metadata, null, 0);
    }
}
