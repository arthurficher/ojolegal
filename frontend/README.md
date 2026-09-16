# OjoLegal — Frontend

SPA Angular 19 (standalone components) para subir contratos PDF y consultar clausulas contra la API local de OjoLegal (`Spring Boot` + Ollama).

## Requisitos

- Node.js LTS + npm
- Backend en `http://localhost:8080` (CORS ya permite `http://localhost:4200`)
- Ollama activo si vas a indexar o consultar (el front solo habla con la API)

```powershell
node -v
npm -v
```

## Estructura

```
frontend/
├── public/                 # assets estaticos (favicon)
├── src/
│   ├── app/
│   │   ├── core/
│   │   │   ├── models/     # interfaces espejo de DTOs del backend
│   │   │   └── services/   # HTTP + sesion (documentId en memoria)
│   │   ├── features/
│   │   │   ├── upload/     # Paso 1: carga e indexacion PDF
│   │   │   └── query/      # Paso 2: consulta RAG
│   │   ├── app.component.* # shell: hero + workspace + footer
│   │   └── app.config.ts   # provideHttpClient y providers
│   ├── environments/
│   │   └── environment.ts  # apiBaseUrl, queryTimeoutMs
│   ├── index.html
│   ├── main.ts
│   └── styles.scss         # tokens globales (--color-*, --font-*)
├── angular.json
├── package.json
└── tsconfig*.json
```

### Capas

| Capa | Rol |
|------|-----|
| `core/models` | Tipos TypeScript alineados con la API (`DocumentUploadResponse`, query, errores) |
| `core/services` | `DocumentApiService`, `QueryApiService`, `SessionService` (signals) |
| `features/*` | UI por caso de uso; validacion de formulario y orquestacion |
| `environments` | URL base y timeout de consultas RAG (hasta 300s en CPU) |

Flujo tipico: **subir PDF** → la API indexa y devuelve `documentId` → `SessionService` lo guarda → **preguntar** con ese id.

Si reinicias el backend, el indice vectorial (en memoria) se pierde: hay que volver a subir el PDF.

## Arranque

Tres procesos (Ollama + API + SPA). Detalle completo en [`../doc/levantar-proyecto.md`](../doc/levantar-proyecto.md).

```powershell
# Terminal 1 — comprobar Ollama
curl.exe http://localhost:11434/api/tags

# Terminal 2 — backend (desde la raiz del repo)
cd c:\projects\ojolegal
.\mvnw.cmd spring-boot:run

# Terminal 3 — frontend
cd c:\projects\ojolegal\frontend
npm install
npm start
```

Abrir [http://localhost:4200](http://localhost:4200).

La API base configurada es `http://localhost:8080/api/v1` (`src/environments/environment.ts`).

## Scripts npm

| Comando | Que hace |
|---------|----------|
| `npm start` | `ng serve` en `:4200` con recarga en caliente |
| `npm run build` | Build de produccion en `dist/` |
| `npm run watch` | Build de desarrollo en modo watch |
| `npm test` | Unit tests (Karma/Jasmine) |

## Checklist rapido

1. Ollama en `:11434`
2. Backend en `:8080`
3. Front en `:4200`
4. Subir un PDF (max. 10MB) y ver `documentId` / chunks
5. Preguntar por una clausula (puede tardar 1–2 min en CPU)

## Referencias

- Cheatsheet de entorno: [`../doc/levantar-proyecto.md`](../doc/levantar-proyecto.md)
- Roadmap y decisiones: [`../ROADMAP.md`](../ROADMAP.md)
