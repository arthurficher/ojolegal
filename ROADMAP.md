# OjoLegal — Roadmap y avance

Backend B2B para analisis y extraccion de clausulas en contratos legales, con IA 100% local (Ollama).

## Stack

| Tecnologia | Version / detalle |
|------------|-------------------|
| Java | 21 |
| Spring Boot | 4.1.0 |
| Spring AI | 2.0.0-RC2 |
| LLM chat | Ollama `llama3.2` |
| Embeddings | Ollama `nomic-embed-text` |
| Vector store (inicio) | `SimpleVectorStore` en memoria |
| PDF | `spring-ai-pdf-document-reader` |

Arquitectura: **monolito** Spring Boot (un solo deployable). Microservicios no aplican en esta fase.

## Metodologia

1. Un paso a la vez; no volcar todo el codigo del proyecto de golpe.
2. Tras cada paso: confirmar antes de avanzar.
3. Explicar el *por que* arquitectonico antes del codigo del paso.
4. Codigo limpio: records, inyeccion por constructor, excepciones tipadas, logs SLF4J.

## Prerequisitos Ollama

```powershell
ollama serve
ollama pull llama3.2
ollama pull nomic-embed-text
ollama list
```

Base URL: `http://localhost:11434` (ver `application.properties`).

## Decisiones tomadas

| Decision | Motivo |
|----------|--------|
| `SimpleVectorStore` en memoria | Prototipo rapido y local; sin dependencia externa. Persistencia/Chroma mas adelante. |
| Chunk ~800 tokens (`TokenTextSplitter`) | Equilibrio entre contexto legal y calidad de embeddings. |
| Temperatura chat 0.2 | Respuestas mas deterministas en analisis contractual. |
| Separar `VectorizationService` del procesamiento PDF | SOLID: una responsabilidad por servicio. |
| RAG explicito (search + PromptTemplate + ChatClient) | Auditable: se ve el contexto legal enviado al LLM; filtro opcional por `document_id`. |
| Delimitadores `<` `>` en el prompt | Evita conflictos con llaves `{ }` frecuentes en texto contractual. |
| Controllers delgados + `/api/v1` | Capa HTTP sin negocio; versionado listo para Angular. |
| CORS explicito (`localhost:4200`) | Sin `*`; origenes por propiedad `ojolegal.cors.allowed-origins`. |

## Avance del roadmap

| Paso | Descripcion | Estado |
|------|-------------|--------|
| 1 | Setup y dependencias (`pom.xml`, Ollama, PDF, vector store) | Hecho |
| 2 | Ingesta y fragmentacion (PDF → chunks) | Hecho |
| 3 | Vectorizacion (embeddings + `SimpleVectorStore`) | Hecho |
| 4 | Orquestacion RAG y LLM | Hecho |
| 5 | Controladores REST | Hecho |

### Detalle por paso

**Paso 1 — Setup**  
Dependencias: Web, Validation, Ollama, PDF reader, `spring-ai-vector-store`. Config Ollama y multipart 10MB.

**Paso 2 — Chunking**  
`DocumentProcessingService`: validar PDF → extraer texto → `TokenTextSplitter` → metadata (`document_id`, `file_name`, `chunk_index`).

**Paso 3 — Vectorizacion**  
- `VectorStoreConfig`: bean `SimpleVectorStore` con `EmbeddingModel` Ollama.
- `VectorizationService`: `vectorStore.add(chunks)`.
- `DocumentProcessingService` invoca la vectorizacion tras enriquecer metadata.

**Paso 4 — RAG**  
- `ChatClientConfig`: bean `ChatClient` sobre el modelo Ollama.
- `RagService`: `similaritySearch` → `PromptTemplate` legal → `ChatClient`.
- DTOs: `ContractQueryRequest` / `ContractQueryResponse`.

**Paso 5 — REST**  
- `POST /api/v1/documents/upload` — multipart PDF → indexacion.
- `POST /api/v1/queries` — JSON pregunta (+ `documentId` opcional) → respuesta RAG.
- `CorsConfig` + validacion Bean Validation en handler.
- Refuerzo upload: firma magica `%PDF-` y sanitizacion de nombre de archivo.
- Compilacion y tests OK.

## Endpoints (Paso 5)

```http
POST /api/v1/documents/upload
Content-Type: multipart/form-data
file=<contrato.pdf>

POST /api/v1/queries
Content-Type: application/json
{ "question": "¿Existen clausulas abusivas de rescision?", "documentId": "<uuid-opcional>" }
```

Ejemplo PowerShell (con app en marcha):

```powershell
curl.exe -X POST http://localhost:8080/api/v1/documents/upload -F "file=@C:\ruta\contrato.pdf"
curl.exe -X POST http://localhost:8080/api/v1/queries -H "Content-Type: application/json" -d "{\"question\":\"¿Hay clausula de penalizacion?\"}"
```

## Siguiente accion

Roadmap inicial de 5 pasos **completado**. Posibles siguientes iteraciones: persistencia del vector store, autenticacion, tests de integracion, o frontend Angular.
