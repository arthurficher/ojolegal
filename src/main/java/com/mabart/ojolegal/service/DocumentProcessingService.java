package com.mabart.ojolegal.service;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.knuddels.jtokkit.api.EncodingType;
import com.mabart.ojolegal.dto.DocumentUploadResponse;
import com.mabart.ojolegal.exception.DocumentProcessingException;
import com.mabart.ojolegal.exception.InvalidFileException;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * Orquesta la ingesta de PDFs: validacion, extraccion, chunking y vectorizacion.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentProcessingService {

    private static final String ALLOWED_CONTENT_TYPE = "application/pdf";
    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024; // 10MB
    
    // Configuracion del chunking optimizada para contratos legales
    private static final int CHUNK_SIZE = 800;  // tokens por fragmento
    private static final int MIN_CHUNK_SIZE_CHARS = 100; // umbral minimo para truncar por puntuacion

    private final VectorizationService vectorizationService;
    
    /**
     * Procesa un archivo PDF: validacion, extraccion, fragmentacion e indexacion vectorial.
     * 
     * @param file Archivo PDF subido
     * @return Response con metadata del procesamiento
     */
    public DocumentUploadResponse processDocument(MultipartFile file) {
        String safeFileName = sanitizeFileName(file.getOriginalFilename());
        try {
            log.info("Iniciando procesamiento de documento: {} ({} bytes)",
                    safeFileName, file.getSize());

            // Paso 1: Validaciones
            validateFile(file);

            // Paso 2: Extraccion de texto del PDF
            List<Document> extractedDocuments = extractTextFromPdf(file);
            log.info("Extraidas {} paginas del PDF", extractedDocuments.size());

            // Paso 3: Fragmentacion (chunking) del texto
            List<Document> chunks = splitIntoChunks(extractedDocuments);
            log.info("Documento fragmentado en {} chunks", chunks.size());

            // Paso 4: Generar ID unico para el documento
            String documentId = generateDocumentId();

            // Paso 5: Agregar metadata a cada chunk
            enrichChunksWithMetadata(chunks, documentId, safeFileName);

            // Paso 6: Vectorizacion (embeddings + almacenamiento en VectorStore)
            vectorizationService.indexChunks(chunks, documentId);

            // Paso 7: Preparar preview de los primeros chunks (para debugging)
            List<String> chunkPreviews = chunks.stream()
                    .limit(3)
                    .map(chunk -> chunk.getText().substring(0, Math.min(100, chunk.getText().length())) + "...")
                    .toList();

            log.info("Procesamiento completado exitosamente para documento {}", documentId);

            return DocumentUploadResponse.success(
                    documentId,
                    safeFileName,
                    file.getSize(),
                    chunks.size(),
                    chunkPreviews
            );

        } catch (InvalidFileException e) {
            log.error("Archivo invalido: {}", e.getMessage());
            throw e;
        } catch (DocumentProcessingException e) {
            log.error("Error de procesamiento: {}", e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Error procesando documento: {}", e.getMessage(), e);
            throw new DocumentProcessingException("Error al procesar el documento", e);
        }
    }

    /**
     * Valida que el archivo sea un PDF valido y respete los limites de tamano
     */
    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new InvalidFileException("El archivo esta vacio");
        }

        if (!ALLOWED_CONTENT_TYPE.equals(file.getContentType())) {
            throw new InvalidFileException(
                    String.format("Tipo de archivo no permitido: %s. Solo se aceptan PDFs",
                            file.getContentType())
            );
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new InvalidFileException(
                    String.format("El archivo excede el tamano maximo permitido de %d MB",
                            MAX_FILE_SIZE / (1024 * 1024))
            );
        }

        if (!hasPdfMagicBytes(file)) {
            throw new InvalidFileException("El contenido del archivo no es un PDF valido");
        }

        log.debug("Validacion de archivo completada ({} bytes)", file.getSize());
    }

    /**
     * Comprueba la firma magica %PDF- ademas del Content-Type del cliente.
     */
    private boolean hasPdfMagicBytes(MultipartFile file) {
        try (var inputStream = file.getInputStream()) {
            byte[] header = inputStream.readNBytes(5);
            return header.length >= 5
                    && header[0] == '%'
                    && header[1] == 'P'
                    && header[2] == 'D'
                    && header[3] == 'F'
                    && header[4] == '-';
        } catch (IOException e) {
            throw new DocumentProcessingException("Error al validar el archivo PDF", e);
        }
    }

    /**
     * Elimina rutas y caracteres de control del nombre de archivo del cliente.
     */
    private String sanitizeFileName(String originalFilename) {
        if (originalFilename == null || originalFilename.isBlank()) {
            return "documento.pdf";
        }

        String name = originalFilename.replace('\\', '/');
        int slash = name.lastIndexOf('/');
        if (slash >= 0) {
            name = name.substring(slash + 1);
        }

        name = name.replaceAll("[\\x00-\\x1F\\x7F]", "").trim();
        if (name.isBlank()) {
            return "documento.pdf";
        }
        return name;
    }
    
    /**
     * Extrae el texto del PDF usando PagePdfDocumentReader de Spring AI
     */
    private List<Document> extractTextFromPdf(MultipartFile file) {
        try {
            ByteArrayResource resource = new ByteArrayResource(file.getBytes());
            PagePdfDocumentReader pdfReader = new PagePdfDocumentReader(resource);
            return pdfReader.get();
        } catch (IOException e) {
            throw new DocumentProcessingException("Error al leer el archivo PDF", e);
        }
    }
    
    /**
     * Divide los documentos extraidos en fragmentos (chunks) usando TokenTextSplitter
     * Configurado para contratos legales con builder (Spring AI 2.0.0-RC2)
     */
    private List<Document> splitIntoChunks(List<Document> documents) {
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withEncodingType(EncodingType.CL100K_BASE)
                .withChunkSize(CHUNK_SIZE)
                .withMinChunkSizeChars(MIN_CHUNK_SIZE_CHARS)
                .withMinChunkLengthToEmbed(5)
                .withMaxNumChunks(10_000)
                .withKeepSeparator(false)
                .build();

        return splitter.apply(documents);
    }
    
    /**
     * Genera un ID unico para el documento
     */
    private String generateDocumentId() {
        return UUID.randomUUID().toString();
    }
    
    /**
     * Enriquece cada chunk con metadata para trazabilidad
     */
    private void enrichChunksWithMetadata(List<Document> chunks, String documentId, String fileName) {
        for (int i = 0; i < chunks.size(); i++) {
            Document chunk = chunks.get(i);
            chunk.getMetadata().put("document_id", documentId);
            chunk.getMetadata().put("file_name", fileName);
            chunk.getMetadata().put("chunk_index", i);
            chunk.getMetadata().put("total_chunks", chunks.size());
        }
    }
}
