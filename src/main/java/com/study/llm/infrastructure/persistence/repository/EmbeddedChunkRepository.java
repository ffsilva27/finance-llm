package com.study.llm.infrastructure.persistence.repository;

import com.study.llm.infrastructure.persistence.entity.EmbeddedChunkEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EmbeddedChunkRepository extends JpaRepository<EmbeddedChunkEntity, Long> {

        /**
         * Busca os chunks mais próximos do embedding informado, utilizando distância
         * cosseno.
         *
         * @param embedding vetor utilizado como referência para a busca
         * @param maxDistance distância máxima do vetor retornado em relação a consulta
         * @param limit     quantidade máxima de resultados
         * @return chunks ordenados pela menor distância cosseno
         */

        @Query(value = """
                        SELECT *
                        FROM embedded_chunks
                        WHERE embedding <=> CAST(:embedding AS vector) <= :maxDistance
                        ORDER BY embedding <=> CAST(:embedding AS vector)
                        LIMIT :limit
                        """, nativeQuery = true)
        List<EmbeddedChunkEntity> findSimilar(
                        @Param("embedding") String embedding,
                        @Param("maxDistance") double maxDistance,
                        @Param("limit") int limit);

}