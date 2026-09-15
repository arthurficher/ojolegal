package com.mabart.ojolegal.exception;

/**
 * Excepcion personalizada para errores en el procesamiento de documentos
 */
public class DocumentProcessingException extends RuntimeException {
    
    public DocumentProcessingException(String message) {
        super(message);
    }
    
    public DocumentProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
