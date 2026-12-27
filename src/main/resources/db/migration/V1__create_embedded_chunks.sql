
CREATE EXTENSION IF NOT EXISTS vector;

CREATE TABLE embedded_chunks (
    id BIGSERIAL PRIMARY KEY,

    content TEXT NOT NULL,

    embedding VECTOR(384) NOT NULL,

    document_title TEXT NOT NULL,
    source VARCHAR(100) NOT NULL,
    source_url TEXT,

    section_category VARCHAR(150),
    section_index INTEGER NOT NULL,

    chunk_index INTEGER NOT NULL,

    CONSTRAINT chk_section_index
        CHECK (section_index >= 0),

    CONSTRAINT chk_chunk_index
        CHECK (chunk_index >= 0)
);
