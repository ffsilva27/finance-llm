
package com.study.llm.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.OnnxEmbeddingModel;
import dev.langchain4j.model.embedding.onnx.PoolingMode;

@Configuration
public class EmbeddingConfiguration {
    @Value("${rag.embedding.model-path}")
    private String modelPath;
    @Value("${rag.embedding.tokenizer-path}")
    private String tokenizerPath;

    /**
     * Configura o modelo ONNX local responsável por gerar embeddings.
     */
    @Bean
    public EmbeddingModel embeddingModel() {

        return new OnnxEmbeddingModel(
                modelPath,
                tokenizerPath,
                PoolingMode.MEAN
        );
    }
}
