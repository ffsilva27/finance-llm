
package com.study.llm.infrastructure.persistence.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;

import com.study.llm.infrastructure.persistence.entity.EmbeddedChunkEntity;
import com.study.llm.infrastructure.persistence.mapper.EmbeddedChunkMapper;
import com.study.llm.infrastructure.persistence.repository.EmbeddedChunkRepository;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;
import com.study.llm.infrastructure.rag.reader.model.DocumentMetadata;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;
import java.util.Arrays;

import dev.langchain4j.data.embedding.Embedding;

@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
@ContextConfiguration(classes = EmbeddedChunkPersistenceServiceTest.JpaTestConfiguration.class)
@Import({
                EmbeddedChunkMapper.class,
                EmbeddedChunkPersistenceService.class
})
@TestPropertySource(properties = {
                "spring.jpa.hibernate.ddl-auto=validate"
})
class EmbeddedChunkPersistenceServiceTest {

        @Autowired
        private EmbeddedChunkPersistenceService persistenceService;

        @Autowired
        private EmbeddedChunkRepository repository;

        @Test
        void shouldPersistEmbeddedChunks() {
                DocumentMetadata metadata = new DocumentMetadata(
                                "Documento de teste",
                                "BANCO_CENTRAL",
                                "https://example.com/documento");

                DocumentSection section = new DocumentSection(
                                "Investimentos",
                                "Conteúdo da seção",
                                0);

                DocumentChunk chunk = new DocumentChunk(
                                "Conteúdo do chunk utilizado no teste de persistência.",
                                metadata,
                                section,
                                0);

                float[] vector = new float[384];
                vector[0] = 0.5f;
                vector[1] = 0.8f;

                Embedding embedding = Embedding.from(vector);

                EmbeddedChunk embeddedChunk = new EmbeddedChunk(chunk, embedding);

                persistenceService.replaceAll(List.of(embeddedChunk));

                repository.flush();

                List<EmbeddedChunkEntity> entities = repository.findAll();

                EmbeddedChunkEntity persistedEntity = entities.stream()
                                .filter(entity -> entity.getContent().equals(chunk.content()))
                                .findFirst()
                                .orElseThrow();

                assertThat(persistedEntity.getDocumentTitle())
                                .isEqualTo(metadata.title());

                assertThat(persistedEntity.getSource())
                                .isEqualTo(metadata.source());

                assertThat(persistedEntity.getSourceUrl())
                                .isEqualTo(metadata.url());

                assertThat(persistedEntity.getSectionCategory())
                                .isEqualTo(section.category());

                assertThat(persistedEntity.getSectionIndex())
                                .isEqualTo(section.index());

                assertThat(persistedEntity.getChunkIndex())
                                .isEqualTo(chunk.index());

                assertThat(persistedEntity.getEmbedding())
                                .containsExactly(vector);

                assertThat(persistedEntity.getId()).isNotNull();
        }

        @Test
        void shouldFindSimilarChunksOrderedByCosineDistanceAndMaxDistance() {
                repository.deleteAllInBatch();

                float[] exactVector = new float[384];
                exactVector[0] = 1.0f;

                float[] closeVector = new float[384];
                closeVector[0] = 0.8f;
                closeVector[1] = 0.6f;

                float[] distantVector = new float[384];
                distantVector[1] = 1.0f;

                repository.saveAll(List.of(
                                createEntity("Exato", exactVector, 0),
                                createEntity("Proximo", closeVector, 1),
                                createEntity("Distante", distantVector, 2)));

                String embedding = Arrays.toString(exactVector);

                // Threshold 0.21: aceita o resultado exato e o próximo.
                List<EmbeddedChunkEntity> results = repository.findSimilar(
                                embedding,
                                0.21,
                                3);

                assertThat(results)
                                .extracting(EmbeddedChunkEntity::getContent)
                                .containsExactly("Exato", "Proximo");

                // Threshold 0.19: descarta o resultado próximo.
                List<EmbeddedChunkEntity> filteredResults = repository.findSimilar(
                                embedding,
                                0.19,
                                3);

                assertThat(filteredResults)
                                .extracting(EmbeddedChunkEntity::getContent)
                                .containsExactly("Exato");

                // O limite continua sendo respeitado.
                List<EmbeddedChunkEntity> limitedResults = repository.findSimilar(
                                embedding,
                                0.21,
                                1);

                assertThat(limitedResults)
                                .hasSize(1)
                                .extracting(EmbeddedChunkEntity::getContent)
                                .containsExactly("Exato");
        }

        private EmbeddedChunkEntity createEntity(
                        String content,
                        float[] embedding,
                        int chunkIndex) {
                EmbeddedChunkEntity entity = new EmbeddedChunkEntity();
                entity.setContent(content);
                entity.setEmbedding(embedding);
                entity.setDocumentTitle("Documento de teste");
                entity.setSource("TEST");
                entity.setSourceUrl("https://example.com");
                entity.setSectionCategory("Investimentos");
                entity.setSectionIndex(0);
                entity.setChunkIndex(chunkIndex);

                return entity;
        }

        @SpringBootConfiguration
        @EntityScan(basePackageClasses = EmbeddedChunkEntity.class)
        @EnableJpaRepositories(basePackageClasses = EmbeddedChunkRepository.class)
        static class JpaTestConfiguration {
        }
}
