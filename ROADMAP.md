# OjoLegal — Roadmap y avance

Backend B2B + frontend Angular para analisis de clausulas en contratos legales, con IA 100% local (Ollama).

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
| Frontend | Angular 19 (standalone) en `frontend/` |

Arquitectura: **monolito** Spring Boot + SPA Angular en el mismo repo (monorepo de fase MVP).

## Metodologia

1. Un paso a la vez; no volcar todo el codigo del proyecto de golpe.
2. Tras cada paso: confirmar antes de avanzar.
3. Explicar el *por que* arquitectonico antes del codigo del paso.
4. Codigo limpio: records, inyeccion por constructor, excepciones tipadas, logs SLF4J.

## Prerequisitos Ollama

```powershell
ollama list
curl.exe http://localhost:11434/api/tags
ollama pull llama3.2
ollama pull nomic-embed-text
```

Base URL: `http://localhost:11434` (ver `application.properties`).

## Decisiones tomadas

| Decision | Motivo |
|----------|--------|
| `SimpleVectorStore` en memoria | Prototipo rapido y local; sin dependencia externa. Persistencia/Chroma mas adelante. |
| Chunk ~800 tokens (`TokenTextSplitter`) | Equilibrio entre contexto legal y calidad de embeddings. |
| Temperatura chat 0.2 | Respuestas mas deterministas en analisis contractual. |
| Separar `VectorizationService` del procesamiento PDF | SOLID: una responsabilidad por servicio. |
| RAG explicito (search + PromptTemplate + ChatClient) | Auditable; filtro opcional por `document_id`. |
| Controllers delgados + `/api/v1` | Capa HTTP sin negocio; versionado listo para Angular. |
| CORS explicito (`localhost:4200`) | Sin `*`; origenes por propiedad `ojolegal.cors.allowed-origins`. |
| Front en `frontend/` (monorepo) | Misma fase/MVP; contrato API en un solo clone. Extraible luego. |

## Avance del roadmap (backend)

| Paso | Descripcion | Estado |
|------|-------------|--------|
| 1 | Setup y dependencias | Hecho |
| 2 | Ingesta y fragmentacion | Hecho |
| 3 | Vectorizacion | Hecho |
| 4 | Orquestacion RAG y LLM | Hecho |
| 5 | Controladores REST | Hecho |

## Avance frontend

| Paso | Descripcion | Estado |
|------|-------------|--------|
| F1 | Scaffold Angular, environments, modelos, servicios HTTP | Hecho |
| F2 | Upload PDF + estado de sesion (`documentId`) | Hecho |
| F3 | Consulta RAG + loading largo + fuentes | Hecho |
| F4 | Pulido UX + documentacion de arranque | Hecho |

### Frontend MVP

- App en [`frontend/`](frontend/)
- `POST` upload y query via `apiBaseUrl = http://localhost:8080/api/v1`
- Timeout de consulta: 300s (Ollama local)
- Una pantalla: carga + consulta; marca OjoLegal en el hero

```powershell
cd frontend
npm install
npm start
```

Abrir `http://localhost:4200` (backend debe estar en `:8080`).

## Endpoints

```http
POST /api/v1/documents/upload
POST /api/v1/queries
GET  /
```

## Siguiente accion

Posibles iteraciones: persistencia del vector store, autenticacion, historial de consultas, proxy/CI del front, o modelo chat mas ligero (`llama3.2:1b`) para latencia.
