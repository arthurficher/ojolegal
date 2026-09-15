package com.mabart.ojolegal.exception;

/**
 * Errores de consulta RAG (pregunta invalida, fallo de retrieval o del LLM).
 */
public class RagQueryException extends RuntimeException {

    public RagQueryException(String message) {
        super(message);
    }

    public RagQueryException(String message, Throwable cause) {
        super(message, cause);
    }
}
