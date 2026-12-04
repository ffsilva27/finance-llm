package com.study.llm.infrastructure.rag.chunk.util;

import dev.langchain4j.model.embedding.onnx.HuggingFaceTokenCountEstimator;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor 
@Component 
public class CountTokenUtil {
    private final HuggingFaceTokenCountEstimator tokenCountEstimator;

    public int countTokens(String text) {
        return tokenCountEstimator.estimateTokenCountInText(text);
    }
}
