
package com.study.llm.infrastructure.rag.chunk.implement;

import java.util.ArrayList;
import java.util.List;

import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import com.study.llm.configuration.ChunkerConfiguration;
import com.study.llm.infrastructure.rag.chunk.ContentSplit;
import com.study.llm.infrastructure.rag.chunk.model.TextSegment;
import com.study.llm.infrastructure.rag.chunk.util.CountTokenUtil;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
@Order(1)
public class SentenceSplitStrategy implements ContentSplit {

    private final ChunkerConfiguration configuration;
    private final CountTokenUtil countTokenUtil;

    /**
     * Divide o segmento em frases quando ultrapassa o limite
     * de tokens permitido.
     *
     * Preserva o separador original na primeira frase e utiliza
     * um espaço entre as frases seguintes.
     *
     * @param segment segmento que será processado
     * @return segmentos resultantes da divisão por frases
     */
    @Override
    public List<TextSegment> split(TextSegment segment) {
        if (countTokenUtil.countTokens(segment.content())
                <= configuration.getMaxSegmentTokens()) {
            return List.of(segment);
        }

        List<TextSegment> sentences = new ArrayList<>();

        String[] parts = segment.content().split("(?<=[.!?])\\s+");
        String separator = segment.separatorBefore();

        for (String part : parts) {
            String sentence = part.trim();

            if (sentence.isBlank()) {
                continue;
            }

            sentences.add(new TextSegment(sentence, separator));
            separator = " ";
        }

        return sentences;
    }
}
