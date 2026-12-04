package com.study.llm.infrastructure.rag.chunk.model;

public record TextSegment(
    String content,
    String separatorBefore
) {
}
