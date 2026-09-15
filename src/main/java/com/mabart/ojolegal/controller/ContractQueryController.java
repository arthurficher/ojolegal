package com.mabart.ojolegal.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mabart.ojolegal.dto.ContractQueryRequest;
import com.mabart.ojolegal.dto.ContractQueryResponse;
import com.mabart.ojolegal.service.RagService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Endpoints de consulta RAG sobre contratos indexados.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/queries")
@RequiredArgsConstructor
public class ContractQueryController {

    private final RagService ragService;

    /**
     * Pregunta en lenguaje natural sobre clausulas del contrato.
     */
    @PostMapping
    public ResponseEntity<ContractQueryResponse> ask(@Valid @RequestBody ContractQueryRequest request) {
        log.info("POST /api/v1/queries (documentId={})", request.documentId());
        return ResponseEntity.ok(ragService.ask(request));
    }
}
