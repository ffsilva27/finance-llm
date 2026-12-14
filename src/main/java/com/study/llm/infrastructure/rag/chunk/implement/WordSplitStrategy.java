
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
@Order(2)
public class WordSplitStrategy implements ContentSplit {

    private final ChunkerConfiguration configuration;
    private final CountTokenUtil countTokenUtil;

    /**
     * Divide o segmento em grupos de palavras quando ultrapassa
     * o limite de tokens permitido.
     *
     * Preserva o separador original no primeiro grupo e utiliza
     * um espaço entre os grupos seguintes.
     *
     * @param segment segmento que será processado
     * @return segmentos resultantes da divisão por palavras
     */
    @Override
    public List<TextSegment> split(TextSegment segment) {
        if (countTokenUtil.countTokens(segment.content())
                <= configuration.getMaxSegmentTokens()) {
            return List.of(segment);
        }

        List<TextSegment> wordsSegments = new ArrayList<>();

        StringBuilder current = new StringBuilder();
        String separator = segment.separatorBefore();

        for (String word : segment.content().split("\\s+")) {
            int wordTokens = countTokenUtil.countTokens(word);

            if (wordTokens > configuration.getMaxSegmentTokens()) {
                throw new IllegalArgumentException(
                    "Uma palavra ultrapassa o limite máximo de tokens: " + wordTokens
                );
            }

            String candidate = current.isEmpty()
                    ? word
                    : current + " " + word;

            if (countTokenUtil.countTokens(candidate)
                    <= configuration.getMaxSegmentTokens()) {
                current.setLength(0);
                current.append(candidate);
                continue;
            }

            wordsSegments.add(
                new TextSegment(current.toString(), separator)
            );

            separator = " ";
            current.setLength(0);
            current.append(word);
        }

        if (!current.isEmpty()) {
            wordsSegments.add(
                new TextSegment(current.toString(), separator)
            );
        }

        return wordsSegments;
    }
}
