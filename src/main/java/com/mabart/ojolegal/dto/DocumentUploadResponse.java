package com.mabart.ojolegal.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Response DTO para el proceso de carga y fragmentacion de documentos
 */
public record DocumentUploadResponse(
        String documentId,
        String fileName,
        long fileSizeBytes,
        int totalChunks,
        List<String> chunkPreviews,
        LocalDateTime processedAt,
        String status
) {
    public static DocumentUploadResponse success(
            String documentId,
            String fileName,
            long fileSizeBytes,
            int totalChunks,
            List<String> chunkPreviews
    ) {
        return new DocumentUploadResponse(
                documentId,
                fileName,
                fileSizeBytes,
                totalChunks,
                chunkPreviews,
                LocalDateTime.now(),
                "SUCCESS"
        );
    }

    public static DocumentUploadResponse error(String fileName, String errorMessage) {
        return new DocumentUploadResponse(
                null,
                fileName,
                0,
                0,
                List.of(),
                LocalDateTime.now(),
                "ERROR: " + errorMessage
        );
    }
}
