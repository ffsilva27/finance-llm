
package com.study.llm.infrastructure.rag.embedding.store;

import java.util.List;

import org.springframework.stereotype.Component;

import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

@Component
public class InMemoryEmbeddedChunkStore {

    private volatile List<EmbeddedChunk> embeddedChunks = List.of();

    public void replaceAll(List<EmbeddedChunk> chunks) {
        this.embeddedChunks = List.copyOf(chunks);
    }

    public List<EmbeddedChunk> findAll() {
        return embeddedChunks;
    }
}
