package com.study.llm.infrastructure.rag.embedding.model;

import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import dev.langchain4j.data.embedding.Embedding;

/**
 * Representa um chunk associado ao seu embedding.
 *
 * @param chunk conteúdo original do chunk e seus metadados
 * @param embedding representação vetorial do conteúdo
 */
public record EmbeddedChunk(
        DocumentChunk chunk,
        Embedding embedding
) {
}