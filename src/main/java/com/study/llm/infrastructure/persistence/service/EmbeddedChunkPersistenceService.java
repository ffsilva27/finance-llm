package com.study.llm.infrastructure.persistence.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.study.llm.infrastructure.persistence.mapper.EmbeddedChunkMapper;
import com.study.llm.infrastructure.persistence.repository.EmbeddedChunkRepository;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

@Service
public class EmbeddedChunkPersistenceService {

    private final EmbeddedChunkRepository repository;
    private final EmbeddedChunkMapper mapper;

    public EmbeddedChunkPersistenceService(
            EmbeddedChunkRepository repository,
            EmbeddedChunkMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Persiste os chunks e seus respectivos embeddings.
     *
     * @param embeddedChunks chunks associados aos embeddings gerados
     */
    @Transactional
    public void saveAll(List<EmbeddedChunk> embeddedChunks) {

        var entities = embeddedChunks.stream()
                .map(mapper::toEntity)
                .toList();

        repository.saveAll(entities);
    }
}