# Diseño: skill Agensi OjoLegal — revisión de riesgos contractuales

Fecha: 2026-12-07  
Estado: aprobado en brainstorming; pendiente de plan de implementación  
Repo de origen: OjoLegal (Spring Boot + Angular + Ollama)  
Producto Agensi: skill portable (no deploy del monorepo)

## 1. Contexto y decisión

Agensi.io es un marketplace de **skills** para agentes (Cursor, Claude Code, Codex, etc.). Un skill es un paquete `SKILL.md` (+ archivos de apoyo), no una aplicación completa.

- **No** empaquetar `legal-assistant-demo` (Flutter + Gemini): demasiado básico.
- **Sí** empaquetar el **método** de OjoLegal como skill vendible.
- **Enfoque A (portable):** el agente del comprador ejecuta el skill; puede usar tools de Agensi (PDF fetch, research) con sus keys; **no** requiere backend Java/Ollama ni `localhost:8080`.
- OjoLegal app B2B permanece como producto aparte.

## 2. Identidad del skill

| Campo | Valor |
|-------|--------|
| Id / carpeta | `ojolegal-contract-risk-review` |
| Nombre listing (tentativo) | Revisión estructurada de riesgos en contratos comerciales (PDF/texto) |
| Idioma | Español (LATAM comercial) |
| Jurisdicción | **Ninguna afirmada** (comercial genérico; sin “derecho paraguayo” en MVP) |
| Modo | One-shot: un contrato → un informe fijo |
| Precio MVP | Free al listar (subir precio cuando haya tracción) |

### Trabajo que hace

Dado un contrato (PDF vía tools de Agensi, path en workspace, o texto pegado), produce un **informe estructurado** anclado al texto del documento: resumen, semáforo, flags citados, redlines sugeridos y disclaimers. No inventa cláusulas ni da asesoría legal jurisdiccional.

### Inputs

- **Obligatorio:** contrato (PDF, texto, o archivo en el workspace del agente).
- **Opcional:** rol del usuario (`parte A`, proveedor, cliente, etc.) y tipo de contrato si lo declara.
- Si falta el documento: el agente debe pedirlo antes de analizar.

### Outputs (secciones fijas)

1. Disclaimer (no es asesoría legal; no garantiza exhaustividad).
2. Resumen ejecutivo (corto).
3. Semáforo por categoría: `RED` / `YELLOW` / `GREEN` / `N/A`.
4. Flags con cita o parafraseo **anclado** al texto.
5. Redlines sugeridos (lenguaje propuesto de negociación; no “ley aplicable”).
6. Preguntas abiertas / datos faltantes en el contrato.

### Límites explícitos

- No afirma derecho de un país ni vigencia normativa.
- No reemplaza abogado.
- Texto ilegible o incompleto → declarar límite y bajar confianza; no fingir revisión completa.
- No pedir API keys ajenas; tools solo las de Agensi si el agente las tiene.
- No chat legal genérico como promesa del listing (MVP).

## 3. Gap: app OjoLegal vs skill Agensi

| OjoLegal (app) | Skill Agensi |
|----------------|--------------|
| Spring Boot + Angular + Ollama local | `SKILL.md` + markdown de apoyo |
| PDF → chunking → embeddings → vector store → Q&A | Agente lee contrato + checklist + plantilla de informe |
| Sesión con `documentId`, RAG top-K | One-shot con anclaje textual |
| Producto B2B desplegable | Método empaquetado; ZIP solo de `skills/...` |

## 4. Flujo del agente (one-shot)

1. **Obtener el contrato** — Pedir PDF/texto si falta; usar tool Agensi de fetch/lectura de PDF cuando esté disponible; si no, path local o texto pegado.
2. **Validar usabilidad** — Texto suficiente y aspecto de contrato; si OCR/escaneo vacío → parar con mensaje claro.
3. **Identificar partes y tipo** — Comprador/vendedor, prestador/cliente, etc.; si no está claro → “preguntas abiertas”.
4. **Recorrer checklist** — Categorías en `references/risk-checklist.md`.
5. **Anclar cada hallazgo** — Cita corta o referencia a cláusula/sección; si no está en el texto → no inventar.
6. **Emitir informe** — Según `templates/review-report.md`.
7. **Parar** — Entregar el informe; follow-up Q&A no es parte del listing MVP.

### Categorías del checklist (MVP)

Objeto/alcance, precio/pago, plazo/renovación, responsabilidad, indemnidad, propiedad intelectual, confidencialidad, terminación, exclusividad, datos personales (si aplica), ley aplicable y foro **solo como dato que figure en el contrato** (no como consejo).

## 5. Estructura de archivos

```
skills/ojolegal-contract-risk-review/
  SKILL.md
  references/
    risk-checklist.md
    anchoring-rules.md
  templates/
    review-report.md
  examples/
    sample-findings.md
  README.md                 # empaquetado ZIP para Agensi (opcional pero útil)
```

- Ubicación en este monorepo: `skills/ojolegal-contract-risk-review/`.
- A Agensi se sube **solo** el ZIP de esa carpeta (no Angular/Spring/Ollama).
- `examples/`: únicamente material **sintético**; sin contratos reales ni PII.

### Tools Agensi (opcionales en listing)

- Lectura/fetch de PDF o páginas.
- Research con citas solo si ayuda a interpretar términos **del propio contrato**, no para inventar marco legal de un país.

## 6. Mapeo código OjoLegal → método del skill

| Origen en código | Reutilización en el skill |
|------------------|---------------------------|
| `DocumentProcessingService.validateFile` + magic `%PDF-` | Exigir contrato usable; rechazar vacío/ilegible |
| Extracción PDF + chunk ~800 tokens | Contratos largos: recorrer por bloques/secciones del checklist; no resumir “de memoria” |
| Metadata `file_name` / `chunk_index` | Identificar fuente en cada flag (cláusula, sección, fragmento) |
| Prompt de `RagService` | Solo contexto del documento; admitir ausencia; no inventar; español; tono preciso |
| Top-K / threshold / respuesta “sin chunks” | Sin evidencia → `N/A` o “no encontrado”; nunca relleno creativo |
| Temperatura 0.2 / respuestas cortas | Informe estructurado y acotado |
| Front: upload → luego query | Orden: documento primero, informe después |
| UI de “fuentes recuperadas” | Cada `RED`/`YELLOW` lleva ancla al texto |
| *(nuevo)* | Checklist, semáforo, redlines, disclaimer fuerte |

**Fuera de alcance del skill:** Spring, Angular, Ollama, vector store, embeddings, API REST.

## 7. Criterios de calificación en Agensi

| Criterio | Cumplimiento |
|----------|--------------|
| Trabajo concreto y reproducible | Un contrato → informe con secciones fijas |
| Instrucciones claras sin adivinar | Pasos numerados + checklist + plantilla |
| Sin obfuscación / sin keys ajenas | Solo markdown/texto; tools Agensi opcionales |
| Hace lo que promete el listing | Revisión one-shot estructurada, no chat legal |
| Original | Método OjoLegal + checklist propio |
| Intent honesto / safety | Disclaimers; sin jurisdicción inventada; incertidumbre marcada |

Requisitos de empaquetado Agensi a respetar al implementar: `SKILL.md` con frontmatter `name` + `description`; ZIP sin ejecutables/jars; sin secretos; trabajo original.

## 8. Errores y edge cases

| Situación | Comportamiento |
|-----------|----------------|
| Sin contrato | Pedir PDF/texto; no usar ejemplo sintético como si fuera del usuario |
| PDF sin texto usable | Declarar límite; no fingir revisión completa |
| Contrato parcial / anexos faltantes | Más `N/A` + preguntas abiertas |
| Usuario pide validez legal en un país | Declinar consejo jurisdiccional; solo reportar lo que diga el contrato (ley/foro) |
| Usuario quiere solo una cláusula | MVP entrega el informe estándar one-shot (o aclara el entregable del listing) |
| Hallazgo sin cita posible | No emitir `RED`/`YELLOW` huérfano; bajar a duda u omitir |

## 9. No-goals (MVP)

- Subir el monorepo o depender de Ollama / API OjoLegal.
- Chat legal genérico o pack multi-skill.
- Modo jurisdicción Paraguay (candidato a v1.1+).
- Scripts ejecutables, jars, `node_modules`.
- Contratos reales en `examples/`.

## 10. Éxito del MVP

Un agente con el skill cargado, ante un PDF o texto de contrato comercial, genera el informe completo anclado al texto **sin** backend OjoLegal. El listing describe ese trabajo y el skill lo cumple.

## 11. Plan de implementación (alto nivel)

Tras aprobación de esta spec → plan detallado (`writing-plans`) y luego:

1. Crear `skills/ojolegal-contract-risk-review/`.
2. Redactar `SKILL.md` (frontmatter + pasos).
3. `references/risk-checklist.md` + `anchoring-rules.md`.
4. `templates/review-report.md`.
5. `examples/sample-findings.md` (sintético).
6. `README.md` de empaquetado ZIP para Agensi.
7. Revisión de humo: ¿un agente puede seguir las instrucciones sin adivinar?

## 12. Decisiones cerradas en brainstorming

- Mercado: **A** — comercial genérico LATAM / español.
- Modo: **1** — revisión one-shot estructurada.
- Q&A anclado al contrato: fuera de MVP (posible v1.1).
- Skill en español; carpeta bajo `skills/` en este repo.
