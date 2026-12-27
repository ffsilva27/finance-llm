package com.study.llm.infrastructure.rag.embedding;

import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.output.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmbeddingServiceTest {

    @Mock
    private EmbeddingModel embeddingModel;

    @InjectMocks
    private EmbeddingService embeddingService;

    @Test
    void shouldGenerateQueryEmbeddingWithQueryPrefix() {
        String query = "Quais são os riscos de investir em ações?";

        Embedding expectedEmbedding = Embedding.from(new float[384]);

        when(embeddingModel.embed(any(TextSegment.class)))
                .thenReturn(Response.from(expectedEmbedding));

        Embedding result = embeddingService.generateQueryEmbedding(query);

        ArgumentCaptor<TextSegment> segmentCaptor =
                ArgumentCaptor.forClass(TextSegment.class);

        verify(embeddingModel).embed(segmentCaptor.capture());

        assertThat(segmentCaptor.getValue().text())
                .isEqualTo("query: " + query);

        assertThat(result).isSameAs(expectedEmbedding);
    }
}