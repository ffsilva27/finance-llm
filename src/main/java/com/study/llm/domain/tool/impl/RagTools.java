
package com.study.llm.domain.tool.impl;

import org.springframework.stereotype.Component;

import com.study.llm.domain.tool.FinanceTools;
import com.study.llm.infrastructure.rag.context.RagContextBuilder;
import com.study.llm.infrastructure.rag.search.SemanticSearchService;

import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RagTools implements FinanceTools {

    private static final int DEFAULT_LIMIT = 5;

    private final SemanticSearchService semanticSearchService;
    private final RagContextBuilder ragContextBuilder;

    /**
     * Pesquisa informações na base documental financeira e retorna
     * o contexto relevante para responder à pergunta.
     *
     * @param question pergunta ou informação que deve ser pesquisada
     * @return contexto documental relevante para a pergunta
     */
    @Tool("""
        Pesquisa informações na base documental sobre mercado financeiro,
        investimentos, regulamentações, B3, Banco Central e CVM.
        Utilize esta ferramenta quando a pergunta exigir conhecimento
        documental ou informações específicas sobre esses assuntos.
        Não utilize para consultas de saldo ou transações financeiras
        pessoais. Se não houver resultados relevantes, informe isso ao usuário.
        """)
    public String searchFinancialKnowledge(String question) {
        var chunks = semanticSearchService.searchSimilarChunks(question, DEFAULT_LIMIT);
        return ragContextBuilder.buildContext(chunks);
    }
}
