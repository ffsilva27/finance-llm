package com.study.llm.infrastructure.rag.search;

import java.util.Arrays;
import java.util.List;

import org.springframework.stereotype.Service;

import com.study.llm.infrastructure.persistence.mapper.EmbeddedChunkMapper;
import com.study.llm.infrastructure.persistence.repository.EmbeddedChunkRepository;
import com.study.llm.infrastructure.rag.embedding.EmbeddingService;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

@Service
public class SemanticSearchService {

    private final EmbeddingService embeddingService;
    private final EmbeddedChunkRepository repository;
    private final EmbeddedChunkMapper mapper;

    public SemanticSearchService(
            EmbeddingService embeddingService,
            EmbeddedChunkRepository repository,
            EmbeddedChunkMapper mapper
    ) {
        this.embeddingService = embeddingService;
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Recupera os chunks semanticamente mais próximos da consulta informada.
     *
     * @param query pergunta utilizada para realizar a busca semântica
     * @param limit quantidade máxima de chunks retornados
     * @return lista de chunks ordenados pela similaridade com a consulta
     */
    public List<EmbeddedChunk> searchSimilarChunks(String query, int limit) {

        var queryEmbedding = embeddingService.generateQueryEmbedding(query);

        String embeddingVector = Arrays.toString(queryEmbedding.vector());

        return repository.findSimilar(embeddingVector, limit)
                .stream()
                .map(mapper::toModel)
                .toList();
    }
}