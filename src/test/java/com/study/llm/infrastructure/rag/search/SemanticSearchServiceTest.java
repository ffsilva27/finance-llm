package com.study.llm.infrastructure.rag.search;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.study.llm.infrastructure.persistence.entity.EmbeddedChunkEntity;
import com.study.llm.infrastructure.persistence.mapper.EmbeddedChunkMapper;
import com.study.llm.infrastructure.persistence.repository.EmbeddedChunkRepository;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.EmbeddingService;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;

import dev.langchain4j.data.embedding.Embedding;

@ExtendWith(MockitoExtension.class)
class SemanticSearchServiceTest {

        @Mock
        private EmbeddingService embeddingService;

        @Mock
        private EmbeddedChunkRepository repository;

        @Mock
        private EmbeddedChunkMapper mapper;

        private SemanticSearchService semanticSearchService;

        @BeforeEach
        void setUp() {
                semanticSearchService = new SemanticSearchService(
                                embeddingService,
                                repository,
                                mapper,
                                0.12);
        }

        @Test
        void shouldSearchSimilarChunksAndConvertResults() {
                String query = "Quais são os riscos de investir em ações?";
                int limit = 5;

                float[] vector = new float[384];
                vector[0] = 1.0f;

                Embedding queryEmbedding = Embedding.from(vector);

                EmbeddedChunkEntity entity = new EmbeddedChunkEntity();

                DocumentMetadata metadata = new DocumentMetadata(
                                "Documento de teste",
                                "B3",
                                "https://example.com");

                DocumentSection section = new DocumentSection(
                                "Investimentos",
                                null,
                                0);

                DocumentChunk chunk = new DocumentChunk(
                                "Conteúdo recuperado pela busca semântica.",
                                metadata,
                                section,
                                0);

                EmbeddedChunk expectedResult = new EmbeddedChunk(
                                chunk,
                                queryEmbedding);

                when(embeddingService.generateQueryEmbedding(query))
                                .thenReturn(queryEmbedding);

                when(repository.findSimilar(
                                org.mockito.ArgumentMatchers.anyString(),
                                org.mockito.ArgumentMatchers.eq(0.12),
                                org.mockito.ArgumentMatchers.eq(limit))).thenReturn(List.of(entity));

                when(mapper.toModel(entity)).thenReturn(expectedResult);

                List<EmbeddedChunk> results = semanticSearchService.searchSimilarChunks(query, limit);

                ArgumentCaptor<String> embeddingCaptor = ArgumentCaptor.forClass(String.class);

                verify(embeddingService).generateQueryEmbedding(query);

                verify(repository).findSimilar(
                                embeddingCaptor.capture(),
                                org.mockito.ArgumentMatchers.eq(0.12),
                                org.mockito.ArgumentMatchers.eq(limit));

                verify(mapper).toModel(entity);

                assertThat(embeddingCaptor.getValue())
                                .isEqualTo(java.util.Arrays.toString(vector));

                assertThat(results)
                                .containsExactly(expectedResult);
        }
}