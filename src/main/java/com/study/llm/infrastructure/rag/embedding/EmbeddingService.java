package com.study.llm.infrastructure.rag.embedding;

import java.util.List;
import java.util.stream.IntStream;

import org.springframework.stereotype.Service;

import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;

@Service
public class EmbeddingService {

    private final EmbeddingModel embeddingModel;

    public EmbeddingService(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    /**
     * Gera embeddings para todos os chunks recebidos.
     *
     * @param chunks lista de chunks que terão seus embeddings gerados
     * @return lista de chunks associados aos respectivos embeddings
     */
    public List<EmbeddedChunk> generateEmbeddings(List<DocumentChunk> chunks) {

        List<TextSegment> segments = chunks.stream()
                .map(chunk -> TextSegment.from("passage: " + chunk.content()))
                .toList();

        List<Embedding> embeddings = embeddingModel.embedAll(segments).content();

        if (chunks.size() != embeddings.size()) {
            throw new IllegalStateException(
                    "Quantidade de chunks diferente da quantidade de embeddings gerados.");
        }

        return IntStream.range(0, chunks.size())
                .mapToObj(index -> new EmbeddedChunk(
                        chunks.get(index),
                        embeddings.get(index)))
                .toList();
    }

    /**
     * Gera o embedding de uma consulta utilizando o prefixo específico
     * para perguntas no modelo de embeddings.
     *
     * @param query texto da consulta que terá seu embedding gerado
     * @return embedding correspondente à consulta
     */
    public Embedding generateQueryEmbedding(String query) {
        TextSegment segment = TextSegment.from("query: " + query);

        return embeddingModel.embed(segment).content();
    }
}