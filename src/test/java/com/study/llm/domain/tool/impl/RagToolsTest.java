
package com.study.llm.domain.tool.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.study.llm.infrastructure.rag.context.RagContextBuilder;
import com.study.llm.infrastructure.rag.search.SemanticSearchService;

@ExtendWith(MockitoExtension.class)
class RagToolsTest {

    @Mock
    private SemanticSearchService semanticSearchService;

    @Mock
    private RagContextBuilder ragContextBuilder;

    private RagTools ragTools;

    @BeforeEach
    void setUp() {
        ragTools = new RagTools(semanticSearchService, ragContextBuilder);
    }

    @Test
    void shouldSearchDocumentsAndBuildContext() {
        String question = "Quais são as responsabilidades da B3?";
        String expectedContext = "CONTEXTO DOCUMENTAL\n\nConteúdo sobre a B3.";

        when(semanticSearchService.searchSimilarChunks(question, 5))
                .thenReturn(List.of());

        when(ragContextBuilder.buildContext(List.of()))
                .thenReturn(expectedContext);

        String result = ragTools.searchFinancialKnowledge(question);

        verify(semanticSearchService).searchSimilarChunks(question, 5);
        verify(ragContextBuilder).buildContext(List.of());

        assertEquals(expectedContext, result);
    }

    @Test
    void shouldReturnEmptyContextWhenNoRelevantChunksAreFound() {
        String question = "Pergunta sem resultados relevantes";

        when(semanticSearchService.searchSimilarChunks(question, 5))
                .thenReturn(List.of());

        when(ragContextBuilder.buildContext(List.of()))
                .thenReturn("");

        String result = ragTools.searchFinancialKnowledge(question);

        assertEquals("", result);
    }
}
