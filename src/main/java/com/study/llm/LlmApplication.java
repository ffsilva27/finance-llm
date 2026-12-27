
package com.study.llm;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.study.llm.infrastructure.persistence.service.EmbeddedChunkPersistenceService;
import com.study.llm.infrastructure.rag.chunk.DocumentChunker;
import com.study.llm.infrastructure.rag.chunk.model.DocumentChunk;
import com.study.llm.infrastructure.rag.embedding.EmbeddingService;
import com.study.llm.infrastructure.rag.embedding.model.EmbeddedChunk;
import com.study.llm.infrastructure.rag.reader.ContextDocumentReader;
import com.study.llm.infrastructure.rag.reader.model.ContextDocument;
import com.study.llm.infrastructure.rag.section.DocumentSectionParser;
import com.study.llm.infrastructure.rag.section.model.DocumentSection;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@SpringBootApplication
@EnableScheduling
public class LlmApplication implements CommandLineRunner {

    private final ContextDocumentReader contextDocumentReader;
    private final DocumentSectionParser documentSectionParser;
    private final DocumentChunker documentChunker;
    private final EmbeddingService embeddingService;
    private final EmbeddedChunkPersistenceService embeddedChunkPersistenceService;

    @Value("${rag.run-ingest:true}")
    private boolean runIngest;

    public LlmApplication(
            ContextDocumentReader contextDocumentReader,
            DocumentSectionParser documentSectionParser,
            DocumentChunker documentChunker,
            EmbeddingService embeddingService,
            EmbeddedChunkPersistenceService embeddedChunkPersistenceService) {
        this.contextDocumentReader = contextDocumentReader;
        this.documentSectionParser = documentSectionParser;
        this.documentChunker = documentChunker;
        this.embeddingService = embeddingService;
        this.embeddedChunkPersistenceService = embeddedChunkPersistenceService;
    }

    public static void main(String[] args) {
        SpringApplication.run(LlmApplication.class, args);
    }

    @Override
    public void run(String... args) {
        if (!runIngest) {
            log.info("Ingestão desabilitada.");
            return;
        }

        try {
            // Leitura de todos os documentos salvos no resources.
            List<ContextDocument> documents = contextDocumentReader.readAndValidate();
            List<DocumentChunk> allChunks = new ArrayList<>();

            log.info("Total de documentos encontrados: {}", documents.size());

            Map<String, Integer> documentsBySource = new HashMap<>();
            Map<String, Integer> sectionsBySource = new HashMap<>();
            Map<String, Integer> chunksBySource = new HashMap<>();

            for (ContextDocument document : documents) {
                String source = document.metadata().source();

                // Para cada documento é feito o tratamento em 1 ou mais seções respeitando os
                // devidos critérios.
                List<DocumentSection> sections = documentSectionParser.parse(document.content());
                List<DocumentChunk> documentChunks = this.createChunks(sections, document);
                allChunks.addAll(documentChunks);

                documentsBySource.merge(source, 1, Integer::sum);
                sectionsBySource.merge(source, sections.size(), Integer::sum);
                chunksBySource.merge(source, documentChunks.size(), Integer::sum);
            }

            log.info("Total de chunks gerados: {}", allChunks.size());
            List<EmbeddedChunk> embeddedChunks = embeddingService.generateEmbeddings(allChunks);
            embeddedChunkPersistenceService.replaceAll(embeddedChunks);
            log.info("Total de embeddings gerados: {}", embeddedChunks.size());

            log.info("========== RESUMO DA INGESTÃO ==========");

            documentsBySource.forEach((source, totalDocuments) -> log.info(
                    "Fonte: {} | Documentos: {} | Seções: {} | Chunks: {}",
                    source,
                    totalDocuments,
                    sectionsBySource.get(source),
                    chunksBySource.get(source)));

        } catch (IOException e) {
            log.error(
                    "Erro ao rodar a ingestão de documentos: {}",
                    e.getMessage(),
                    e);
        }

        log.info("Running...");
    }

    private List<DocumentChunk> createChunks(List<DocumentSection> sections, ContextDocument document) {
        return sections.stream()
                .flatMap(section -> documentChunker
                        .chunk(section, document.metadata())
                        .stream())
                .toList();
    }
}
