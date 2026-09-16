# OjoLegal — Levantar entorno (cheatsheet)

Guia rapida para Ollama, backend Spring Boot y frontend Angular en Windows (PowerShell).

Estado actual: API REST completa + MVP Angular (upload PDF + consulta RAG).

---

## 1. Ollama (obligatorio para IA local)

La app espera Ollama en `http://localhost:11434`.

Modelos en `application.properties`:
- Chat: `llama3.2`
- Embeddings: `nomic-embed-text`

### Instalar (solo la primera vez)

1. Descargar desde [https://ollama.com/download](https://ollama.com/download)
2. Instalar y reiniciar la terminal si hace falta

### Descargar modelos (solo la primera vez)

```powershell
ollama pull llama3.2
ollama pull nomic-embed-text
```

### Comprobar que esta activo

En Windows, Ollama suele correr en segundo plano. No hace falta `ollama serve` si ya responde:

```powershell
curl.exe http://localhost:11434/api/tags
ollama list
ollama ps
```

Si `ollama serve` dice que el puerto `11434` ya esta en uso, **Ollama ya esta activo**.

```powershell
ollama stop llama3.2        # liberar RAM
ollama stop nomic-embed-text
```

---

## 2. Requisitos

- Java 21
- Maven wrapper (`mvnw.cmd`) o Maven
- Node.js LTS + npm (frontend)
- Ollama con los modelos de arriba

```powershell
java -version
node -v
npm -v
```

---

## 3. Backend (Spring Boot)

Desde `c:\projects\ojolegal`:

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```

API: `http://localhost:8080`  
Info: `GET http://localhost:8080/`

---

## 4. Frontend (Angular)

En otra terminal:

```powershell
cd c:\projects\ojolegal\frontend
npm install
npm start
```

UI: `http://localhost:4200`  
API base: `http://localhost:8080/api/v1` (ver `src/environments/environment.ts`)

CORS del backend ya permite `http://localhost:4200`.

### Checklist de prueba manual

1. Ollama responde en `:11434`
2. Backend en `:8080`
3. Front en `:4200`
4. Subir un PDF (max 10MB) → ver `documentId` y chunks
5. Preguntar por una clausula → esperar (puede tardar 1–2 min en CPU)
6. Ver respuesta + fuentes

Si reinicias el backend, vuelve a subir el PDF (indice en memoria).

---

## 5. Orden tipico al sentarte a trabajar

1. Verificar Ollama: `curl.exe http://localhost:11434/api/tags`
2. Backend: `.\mvnw.cmd spring-boot:run`
3. Frontend: `cd frontend; npm start`
4. Abrir `http://localhost:4200`

---

## 6. Problemas frecuentes

| Sintoma | Que revisar |
|--------|-------------|
| Conexion rechazada a `:11434` | Abrir app Ollama |
| Modelo no encontrado | `ollama pull llama3.2` / `nomic-embed-text` |
| Timeout en consulta | Normal en CPU; el front espera hasta 300s |
| CORS en el navegador | Backend en `:8080` y origen `:4200` |
| Puerto 8080/4200 ocupado | Cerrar el proceso previo |
| “No hay documento en sesion” | Subir PDF otra vez tras reiniciar backend |
| `node` no reconocido | Instalar Node LTS y abrir terminal nueva |

---

## Referencia de config

Backend: `src/main/resources/application.properties`

- `spring.ai.ollama.base-url=http://localhost:11434`
- `spring.ai.ollama.chat.model=llama3.2`
- `spring.ai.ollama.embedding.model=nomic-embed-text`
- `ojolegal.cors.allowed-origins=http://localhost:4200`
- Upload PDF max: `10MB`

Frontend: `frontend/src/environments/environment.ts`

- `apiBaseUrl=http://localhost:8080/api/v1`
- `queryTimeoutMs=300000`
