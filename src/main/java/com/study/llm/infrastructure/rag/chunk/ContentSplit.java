package com.study.llm.infrastructure.rag.chunk;

import java.util.List;

import com.study.llm.infrastructure.rag.chunk.model.TextSegment;

public interface ContentSplit {
    List<TextSegment> split(TextSegment content);
}
