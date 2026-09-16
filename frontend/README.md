# OjoLegal — Frontend

SPA Angular 19 (standalone) para subir contratos PDF y consultar clausulas via la API local.

## Arranque

```powershell
# Terminal 1 — backend
cd c:\projects\ojolegal
.\mvnw.cmd spring-boot:run

# Terminal 2 — frontend
cd c:\projects\ojolegal\frontend
npm install
npm start
```

Abrir [http://localhost:4200](http://localhost:4200).

## Estructura

- `src/app/core` — modelos, servicios HTTP, sesion (`documentId`)
- `src/app/features/upload` — carga e indexacion PDF
- `src/app/features/query` — consulta RAG
- `src/environments/environment.ts` — `apiBaseUrl` y timeout

Mas detalle en [`../doc/levantar-proyecto.md`](../doc/levantar-proyecto.md) y [`../ROADMAP.md`](../ROADMAP.md).
