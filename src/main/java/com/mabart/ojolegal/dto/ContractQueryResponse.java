package com.mabart.ojolegal.dto;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Respuesta de una consulta RAG sobre clausulas contractuales.
 */
public record ContractQueryResponse(
        String question,
        String answer,
        int retrievedChunkCount,
        List<String> sourcePreviews,
        String documentIdFilter,
        LocalDateTime answeredAt
) {
    public static ContractQueryResponse of(
            String question,
            String answer,
            int retrievedChunkCount,
            List<String> sourcePreviews,
            String documentIdFilter
    ) {
        return new ContractQueryResponse(
                question,
                answer,
                retrievedChunkCount,
                sourcePreviews,
                documentIdFilter,
                LocalDateTime.now()
        );
    }
}
