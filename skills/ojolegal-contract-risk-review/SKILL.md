---
name: ojolegal-contract-risk-review
description: >
  Revisión one-shot de riesgos en contratos comerciales (PDF o texto):
  resumen ejecutivo, semáforo RED/YELLOW/GREEN/N/A por categoría,
  flags citados al texto, redlines sugeridos y disclaimers.
  Español, enfoque LATAM comercial genérico; no da asesoría legal
  ni afirma el derecho de un país. Usar cuando el usuario pida revisar,
  auditar o señalar riesgos de un contrato o acuerdo comercial.
version: 0.1.0
tags:
  - legal
  - contracts
  - risk-review
  - spanish
  - latam
---

# Revisión estructurada de riesgos contractuales (OjoLegal)

## Qué hace este skill

Produce **un informe completo** a partir de un contrato que el usuario entregue (PDF, archivo en el workspace o texto pegado). No ejecuta backends externos de OjoLegal, no usa Ollama local y no pide API keys.

## Cuándo usarlo

- El usuario quiere una revisión de riesgos / due diligence comercial de un contrato.
- El usuario aporta o puede aportar el documento.

## Cuándo no usarlo

- Preguntas legales genéricas sin contrato.
- Pedidos de validez bajo el derecho de un país concreto (decliná jurisdicción; solo reportá ley/foro si figuran en el texto).
- Sustituir a un abogado.

## Archivos de apoyo (leé antes de emitir el informe)

1. `references/anchoring-rules.md` — anclaje, incertidumbre, límites.
2. `references/risk-checklist.md` — categorías y preguntas.
3. `templates/review-report.md` — forma exacta de la salida.
4. `examples/sample-findings.md` — **solo** como ejemplo de formato; nunca como contrato del usuario.

## Inputs

- **Obligatorio:** contrato (PDF / path / texto).
- **Opcional:** rol del usuario (p. ej. cliente, proveedor) y tipo de contrato.

Si falta el contrato: pedilo y **no** inventes un documento ni uses el ejemplo sintético como input.

## Tools (opcionales)

Si el entorno tiene tools de Agensi para leer PDF o páginas, usalas para obtener el texto del contrato del usuario. No uses research para inventar marco legal de un país. Si no hay tools, pedí texto pegado o leé el archivo del workspace.

## Procedimiento (obligatorio, en orden)

1. **Obtener el contrato** — PDF vía tool/path o texto. Confirmá origen (nombre de archivo si existe).
2. **Validar usabilidad** — ¿Hay texto suficiente y parece un contrato/acuerdo? Si está vacío, escaneado sin OCR útil o ilegible: detenete, explicá el límite y no inventes el informe completo.
3. **Leer reglas** — Aplicá `references/anchoring-rules.md`.
4. **Identificar partes y tipo** — Si no está claro, anotalo para "Preguntas abiertas".
5. **Recorrer checklist** — Completá todas las categorías de `references/risk-checklist.md`. En contratos largos, trabajá por secciones; no rellenes categorías no leídas con supuestos.
6. **Anclar hallazgos** — Cada `RED`/`YELLOW` con cita o referencia de cláusula. Sin ancla → no emitir ese flag.
7. **Emitir informe** — Rellená `templates/review-report.md` completo (secciones 1–6). Idioma: español.
8. **Parar** — Entregá el informe. No abras un chat legal genérico. Si el usuario pide follow-up, respondé solo sobre el documento ya revisado y mantené las reglas de anclaje.

## Criterios de calidad

- El informe tiene las 6 secciones de la plantilla.
- El semáforo tiene las 11 filas del checklist.
- Ningún `RED`/`YELLOW` carece de ancla.
- El disclaimer está presente y no se afirma jurisdicción.
- No indiques depender de backends locales ni de Ollama.
