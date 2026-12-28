
package com.study.llm.infrastructure.rag.search;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

import com.study.llm.infrastructure.rag.embedding.EmbeddingService;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

@SpringBootTest(properties = {
        "rag.run-ingest=true",
        "OPENROUTER_API_KEY=test-key",
        "TELEGRAM_TOKEN=test-token"
})
class SemanticSearchIntegrationTest {

    @Autowired
    private SemanticSearchService semanticSearchService;

    @Autowired
    private EmbeddingService embeddingService;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void shouldRetrieveRelevantChunksForRealQueries() {

        Map<String, String> queries = new LinkedHashMap<>();

        queries.put(
                "B3",
                "Quais são as responsabilidades da B3 no mercado financeiro brasileiro?");

        queries.put(
                "Banco Central",
                "Quais são as principais atribuições do Banco Central do Brasil?");

        queries.put(
                "CVM",
                "Qual é o papel da CVM na fiscalização do mercado de capitais?");

        queries.put(
                "Fora do domínio",
                "Como preparar um bolo de chocolate?");

        int limit = 5;

        queries.forEach((category, query) -> {

            List<EmbeddedChunk> results = semanticSearchService.searchSimilarChunks(query, limit);

            System.out.println("\n========================================");
            System.out.println("CATEGORIA: " + category);
            System.out.println("PERGUNTA: " + query);
            System.out.println("RESULTADOS: " + results.size());
            System.out.println("========================================");

            for (int i = 0; i < results.size(); i++) {

                var chunk = results.get(i).chunk();

                System.out.println("\n--- RESULTADO " + (i + 1) + " ---");
                System.out.println("Fonte: " + chunk.metadata().source());
                System.out.println("Documento: " + chunk.metadata().title());
                System.out.println("Seção: " + chunk.section().category());
                System.out.println("Índice da seção: " + chunk.section().index());
                System.out.println("Índice do chunk: " + chunk.index());
                System.out.println("Conteúdo:");
                System.out.println(chunk.content());
            }
            
            System.out.println("\n========== " + category + " ==========");
            System.out.println("Pergunta: " + query);

            printTopDistances(query, limit);
        });
    }

    private void printTopDistances(String query, int limit) {
        var queryEmbedding = embeddingService.generateQueryEmbedding(query);
        String vector = Arrays.toString(queryEmbedding.vector());

        String sql = """
                SELECT id,
                       document_title,
                       source,
                       chunk_index,
                       embedding <=> CAST(? AS vector) AS cosine_distance
                FROM embedded_chunks
                ORDER BY embedding <=> CAST(? AS vector)
                LIMIT ?
                """;

        jdbcTemplate.query(sql, (rs, rowNum) -> {
            System.out.printf(
                    "ID: %d | Fonte: %s | Documento: %s | Chunk: %d | Distância: %.6f%n",
                    rs.getLong("id"),
                    rs.getString("source"),
                    rs.getString("document_title"),
                    rs.getInt("chunk_index"),
                    rs.getDouble("cosine_distance"));
            return null;
        }, vector, vector, limit);
    }
}
