package com.mabart.ojolegal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Solicitud de consulta RAG sobre contratos indexados.
 *
 * @param question pregunta en lenguaje natural
 * @param documentId opcional; si viene, limita la busqueda a ese documento
 */
public record ContractQueryRequest(
        @NotBlank(message = "La pregunta es obligatoria")
        @Size(max = 2000, message = "La pregunta no puede superar 2000 caracteres")
        String question,

        String documentId
) {
}
