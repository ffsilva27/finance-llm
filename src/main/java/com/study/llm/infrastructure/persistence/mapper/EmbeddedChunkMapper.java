package com.study.llm.infrastructure.persistence.mapper;

import org.springframework.stereotype.Component;

import com.study.llm.infrastructure.persistence.entity.EmbeddedChunkEntity;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;

import dev.langchain4j.data.embedding.Embedding;

@Component
public class EmbeddedChunkMapper {

    public EmbeddedChunkEntity toEntity(EmbeddedChunk embeddedChunk) {

        DocumentChunk chunk = embeddedChunk.chunk();
        DocumentMetadata metadata = chunk.metadata();
        DocumentSection section = chunk.section();

        EmbeddedChunkEntity entity = new EmbeddedChunkEntity();

        entity.setContent(chunk.content());
        entity.setEmbedding(embeddedChunk.embedding().vector());
        entity.setDocumentTitle(metadata.title());
        entity.setSource(metadata.source());
        entity.setSourceUrl(metadata.url());
        entity.setSectionCategory(section.category());
        entity.setSectionIndex(section.index());
        entity.setChunkIndex(chunk.index());

        return entity;
    }

    public EmbeddedChunk toModel(EmbeddedChunkEntity entity) {

        DocumentMetadata metadata = new DocumentMetadata(
                entity.getDocumentTitle(),
                entity.getSource(),
                entity.getSourceUrl()
        );

        DocumentSection section = new DocumentSection(
                entity.getSectionCategory(),
                null,
                entity.getSectionIndex()
        );

        DocumentChunk chunk = new DocumentChunk(
                entity.getContent(),
                metadata,
                section,
                entity.getChunkIndex()
        );

        Embedding embedding = Embedding.from(entity.getEmbedding());

        return new EmbeddedChunk(chunk, embedding);
    }
}