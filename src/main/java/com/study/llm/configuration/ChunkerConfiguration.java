package com.study.llm.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;
import lombok.Getter;

@Getter 
@Configuration 
public class ChunkerConfiguration {

    @Value("${chunker.max-tokens}")
    private int maxTokens;

    @Value("${chunker.overlap-tokens}")
    private int overlapTokens;

    private int maxSegmentTokens;

    @PostConstruct
    public void init() {
        if (maxTokens <= 0 || overlapTokens < 0 || overlapTokens >= maxTokens) {
            throw new IllegalStateException(
                "Configuração inválida: verifique chunker.max-tokens e chunker.overlap-tokens."
            );
        }
        maxSegmentTokens = maxTokens - overlapTokens;
    }

}
