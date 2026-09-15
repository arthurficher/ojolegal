package com.mabart.ojolegal.exception;

/**
 * Excepcion para archivos invalidos (formato, tamano, etc.)
 */
public class InvalidFileException extends RuntimeException {
    
    public InvalidFileException(String message) {
        super(message);
    }
}
