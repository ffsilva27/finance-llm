package com.study.llm.infrastructure.persistence.repository;

import com.study.llm.infrastructure.persistence.entity.EmbeddedChunkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EmbeddedChunkRepository extends JpaRepository<EmbeddedChunkEntity, Long> {
}