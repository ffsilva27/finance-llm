
package com.study.llm.infrastructure.rag.embedding.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

class InMemoryEmbeddedChunkStoreTest {

    private InMemoryEmbeddedChunkStore store;

    @BeforeEach
    void setUp() {
        store = new InMemoryEmbeddedChunkStore();
    }

    @Test
    void shouldReturnEmptyListWhenInitialized() {
        assertEquals(List.of(), store.findAll());
    }

    @Test
    void shouldStoreAndReturnEmbeddedChunks() {
        List<EmbeddedChunk> chunks = List.of();

        store.replaceAll(chunks);

        assertEquals(chunks, store.findAll());
    }

    @Test
    void shouldNotAllowModificationOfReturnedList() {
        store.replaceAll(List.of());

        assertThrows(
                UnsupportedOperationException.class,
                () -> store.findAll().add(null));
    }
}
