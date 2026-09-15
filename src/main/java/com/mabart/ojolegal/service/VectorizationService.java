package com.mabart.ojolegal.service;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import com.mabart.ojolegal.exception.DocumentProcessingException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Indexa fragmentos de contrato en el vector store usando embeddings locales (Ollama).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VectorizationService {

    private final VectorStore vectorStore;

    /**
     * Genera embeddings de los chunks y los almacena en el vector store.
     *
     * @param chunks fragmentos con metadata ya enriquecida
     * @param documentId identificador del documento origen (trazabilidad en logs)
     */
    public void indexChunks(List<Document> chunks, String documentId) {
        if (chunks == null || chunks.isEmpty()) {
            throw new DocumentProcessingException(
                    "No hay fragmentos para vectorizar del documento " + documentId);
        }

        try {
            log.info("Indexando {} chunks del documento {} en el vector store",
                    chunks.size(), documentId);
            vectorStore.add(chunks);
            log.info("Vectorizacion completada para documento {} ({} chunks)",
                    documentId, chunks.size());
        } catch (DocumentProcessingException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error al vectorizar documento {}: {}", documentId, e.getMessage(), e);
            throw new DocumentProcessingException(
                    "Error al vectorizar el documento " + documentId, e);
        }
    }
}
