
package com.study.llm.infrastructure.rag.context;

import java.util.List;

import org.springframework.stereotype.Component;

import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;

@Component
public class RagContextBuilder {

    /**
     * Monta o contexto documental a partir dos chunks recuperados.
     *
     * @param chunks chunks recuperados pela busca semântica
     * @return texto organizado para utilização como contexto pelo LLM
     */
    public String buildContext(List<EmbeddedChunk> chunks) {

        if (chunks == null || chunks.isEmpty()) {
            return "";
        }

        StringBuilder context = new StringBuilder();
        context.append("CONTEXTO DOCUMENTAL\n\n");

        for (EmbeddedChunk embeddedChunk : chunks) {

            var chunk = embeddedChunk.chunk();
            var metadata = chunk.metadata();

            if (metadata != null) {
                appendMetadata(context, "Fonte", metadata.source());
                appendMetadata(context, "Documento", metadata.title());
            }

            context.append(chunk.content())
                    .append("\n\n");

            context.append("---\n\n");
        }

        return context.toString().trim();
    }

    private void appendMetadata(StringBuilder context, String label, String value) {
        if (value != null && !value.isBlank()) {
            context.append(label)
                    .append(": ")
                    .append(value)
                    .append("\n");
        }
    }
}
