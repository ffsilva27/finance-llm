
package com.study.llm.infrastructure.persistence.entity;

import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "embedded_chunks")
public class EmbeddedChunkEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = 384)
    @Column(name = "embedding", nullable = false, columnDefinition = "vector(384)")
    private float[] embedding;

    @Column(name = "document_title", nullable = false, columnDefinition = "TEXT")
    private String documentTitle;

    @Column(name = "source", nullable = false, length = 100)
    private String source;

    @Column(name = "source_url", columnDefinition = "TEXT")
    private String sourceUrl;

    @Column(name = "section_category", length = 150)
    private String sectionCategory;

    @Column(name = "section_index", nullable = false)
    private Integer sectionIndex;

    @Column(name = "chunk_index", nullable = false)
    private Integer chunkIndex;

}
