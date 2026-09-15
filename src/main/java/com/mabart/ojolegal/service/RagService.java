package com.mabart.ojolegal.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.template.st.StTemplateRenderer;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.mabart.ojolegal.dto.ContractQueryRequest;
import com.mabart.ojolegal.dto.ContractQueryResponse;
import com.mabart.ojolegal.exception.RagQueryException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Orquesta RAG: retrieval semantico sobre el vector store + prompt al LLM local.
 * Separa retrieval del chat para poder auditar el contexto usado en analisis legal.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RagService {

    private static final int TOP_K = 3;
    private static final double SIMILARITY_THRESHOLD = 0.45;

    /**
     * Delimitadores &lt; &gt; evitan conflictos con llaves en texto contractual.
     */
    private static final PromptTemplate LEGAL_RAG_PROMPT = PromptTemplate.builder()
            .renderer(StTemplateRenderer.builder()
                    .startDelimiterToken('<')
                    .endDelimiterToken('>')
                    .build())
            .template("""
                    Eres un asistente legal especializado en analisis de contratos.
                    Responde unicamente con base en el contexto proporcionado.
                    Si la informacion no esta en el contexto, indicalo de forma clara.
                    No inventes clausulas ni datos que no aparezcan en el contexto.
                    Responde en espanol, de forma precisa, profesional y concisa (maximo 8 frases).

                    Contexto del contrato:
                    ---------------------
                    <context>
                    ---------------------

                    Pregunta del usuario:
                    <question>
                    """)
            .build();

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    /**
     * Responde una pregunta sobre contratos indexados mediante RAG.
     */
    public ContractQueryResponse ask(ContractQueryRequest request) {
        if (request == null || !StringUtils.hasText(request.question())) {
            throw new RagQueryException("La pregunta es obligatoria");
        }

        String question = request.question().trim();
        String documentIdFilter = StringUtils.hasText(request.documentId())
                ? request.documentId().trim()
                : null;

        try {
            List<Document> relevantChunks = retrieveRelevantChunks(question, documentIdFilter);

            if (relevantChunks.isEmpty()) {
                log.warn("Sin chunks relevantes para la pregunta (documentId={})", documentIdFilter);
                return ContractQueryResponse.of(
                        question,
                        "No se encontro contexto relevante en los contratos indexados "
                                + "para responder a esa pregunta. Verifica que el documento "
                                + "haya sido cargado y vectorizado.",
                        0,
                        List.of(),
                        documentIdFilter
                );
            }

            String context = relevantChunks.stream()
                    .map(Document::getText)
                    .collect(Collectors.joining("\n\n---\n\n"));

            String userPrompt = LEGAL_RAG_PROMPT.render(Map.of(
                    "context", context,
                    "question", question
            ));

            log.info("Invocando LLM con {} chunks de contexto (documentId={})",
                    relevantChunks.size(), documentIdFilter);

            String answer = chatClient.prompt()
                    .user(userPrompt)
                    .call()
                    .content();

            if (!StringUtils.hasText(answer)) {
                throw new RagQueryException("El modelo no devolvio una respuesta");
            }

            List<String> sourcePreviews = relevantChunks.stream()
                    .map(this::toSourcePreview)
                    .toList();

            return ContractQueryResponse.of(
                    question,
                    answer.trim(),
                    relevantChunks.size(),
                    sourcePreviews,
                    documentIdFilter
            );
        } catch (RagQueryException e) {
            throw e;
        } catch (Exception e) {
            log.error("Error en consulta RAG: {}", e.getMessage(), e);
            throw new RagQueryException("Error al consultar el modelo de lenguaje", e);
        }
    }

    private List<Document> retrieveRelevantChunks(String question, String documentIdFilter) {
        SearchRequest.Builder builder = SearchRequest.builder()
                .query(question)
                .topK(TOP_K)
                .similarityThreshold(SIMILARITY_THRESHOLD);

        if (documentIdFilter != null) {
            // Filtra por metadata document_id (UUID generado en la ingesta)
            builder.filterExpression("document_id == '" + documentIdFilter + "'");
        }

        List<Document> results = vectorStore.similaritySearch(builder.build());
        log.debug("Similarity search devolvio {} documentos", results.size());
        return results;
    }

    private String toSourcePreview(Document chunk) {
        String text = chunk.getText() != null ? chunk.getText() : "";
        String preview = text.substring(0, Math.min(120, text.length()));
        if (text.length() > 120) {
            preview = preview + "...";
        }

        Object fileName = chunk.getMetadata().get("file_name");
        Object chunkIndex = chunk.getMetadata().get("chunk_index");
        return String.format("[%s | chunk %s] %s",
                fileName != null ? fileName : "desconocido",
                chunkIndex != null ? chunkIndex : "?",
                preview);
    }
}
