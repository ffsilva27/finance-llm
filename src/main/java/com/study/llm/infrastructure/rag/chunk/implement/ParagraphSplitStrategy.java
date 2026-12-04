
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
@Order(0)
public class ParagraphSplitStrategy implements ContentSplit {

    private final ChunkerConfiguration configuration;
    private final CountTokenUtil countTokenUtil;

    /**
     * Divide o segmento em parágrafos quando ultrapassa o limite
     * de tokens permitido.
     *
     * Preserva o separador original no primeiro parágrafo e utiliza
     * duas quebras de linha entre os parágrafos seguintes.
     *
     * @param segment segmento que será processado
     * @return segmentos resultantes da divisão por parágrafos
     */
    @Override
    public List<TextSegment> split(TextSegment segment) {
        if (countTokenUtil.countTokens(segment.content())
                <= configuration.getMaxSegmentTokens()) {
            return List.of(segment);
        }

        List<TextSegment> paragraphs = new ArrayList<>();

        String[] parts = segment.content().split("\\R\\s*\\R");
        String separator = segment.separatorBefore();

        for (String part : parts) {
            String paragraph = part.trim();

            if (paragraph.isBlank()) {
                continue;
            }

            paragraphs.add(new TextSegment(paragraph, separator));
            separator = "\n\n";
        }

        return paragraphs;
    }
}
