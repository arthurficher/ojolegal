package com.mabart.ojolegal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.mabart.ojolegal.dto.DocumentUploadResponse;
import com.mabart.ojolegal.exception.InvalidFileException;
import com.mabart.ojolegal.service.DocumentProcessingService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Endpoints de carga de contratos PDF. Sin logica de negocio: delega al servicio.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentProcessingService documentProcessingService;

    /**
     * Sube un PDF, lo fragmenta y lo indexa en el vector store.
     *
     * @param file archivo multipart con content-type application/pdf
     */
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentUploadResponse> upload(@RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("El archivo es obligatorio");
        }

        log.info("POST /api/v1/documents/upload recibido ({} bytes)", file.getSize());
        DocumentUploadResponse response = documentProcessingService.processDocument(file);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
