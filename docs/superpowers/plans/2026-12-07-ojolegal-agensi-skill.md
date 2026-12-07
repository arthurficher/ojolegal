# OjoLegal Agensi Contract Risk Review Skill — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Crear el paquete MVP `skills/ojolegal-contract-risk-review/` (SKILL.md + references + templates + example + README de empaquetado) listable en Agensi, sin depender del backend OjoLegal.

**Architecture:** Skill portable one-shot: el agente obtiene un contrato (PDF/texto), valida que sea usable, recorre un checklist de riesgos comerciales genéricos (LATAM/ES), ancla cada hallazgo al texto y emite un informe con plantilla fija. No hay Java, Ollama ni API local; opcionalmente tools de Agensi solo para leer PDF.

**Tech Stack:** Markdown (`SKILL.md` con frontmatter YAML), referencias y plantillas en español; empaquetado ZIP para Agensi; verificación por checklist estructural (PowerShell).

**Spec:** `docs/superpowers/specs/2026-12-07-ojolegal-agensi-skill-design.md`

## Global Constraints

- Carpeta exacta: `skills/ojolegal-contract-risk-review/`
- Idioma de todos los archivos del skill: español
- Jurisdicción: ninguna afirmada (comercial genérico; sin derecho paraguayo en MVP)
- Modo: one-shot (un contrato → un informe); no chat legal genérico
- Sin dependencias de Ollama, `localhost:8080`, Spring ni Angular
- Sin ejecutables, jars, secretos ni contratos reales / PII en `examples/`
- Frontmatter de `SKILL.md` debe incluir `name` y `description`
- Semáforo solo: `RED` | `YELLOW` | `GREEN` | `N/A`
- Commits en español, tipo + resumen (convención del repo)
- No subir el monorepo a Agensi: solo ZIP de la carpeta del skill

## File structure (locked)

| Path | Responsibility |
|------|----------------|
| `skills/ojolegal-contract-risk-review/SKILL.md` | Instrucciones paso a paso del agente + frontmatter listing |
| `skills/ojolegal-contract-risk-review/references/anchoring-rules.md` | Reglas de anclaje, incertidumbre, anti-alucinación, límites legales |
| `skills/ojolegal-contract-risk-review/references/risk-checklist.md` | Categorías de riesgo y preguntas de revisión |
| `skills/ojolegal-contract-risk-review/templates/review-report.md` | Plantilla de salida del informe |
| `skills/ojolegal-contract-risk-review/examples/sample-findings.md` | Ejemplo sintético de informe (no es un contrato real) |
| `skills/ojolegal-contract-risk-review/README.md` | Cómo empaquetar/listar en Agensi; gap app vs skill |

No modificar código Java/Angular del monorepo en este plan.

---

### Task 1: Scaffold + reglas de anclaje

**Files:**
- Create: `skills/ojolegal-contract-risk-review/references/anchoring-rules.md`
- Create directories: `skills/ojolegal-contract-risk-review/{references,templates,examples}/`

**Interfaces:**
- Consumes: spec §4–§8 (anclaje, edge cases, límites)
- Produces: `references/anchoring-rules.md` que `SKILL.md` citará como lectura obligatoria antes del informe

- [ ] **Step 1: Crear directorios**

Run (PowerShell, desde la raíz del repo `c:\projects\ojolegal`):

```powershell
New-Item -ItemType Directory -Force -Path @(
  "skills/ojolegal-contract-risk-review/references",
  "skills/ojolegal-contract-risk-review/templates",
  "skills/ojolegal-contract-risk-review/examples"
) | Out-Null
```

Expected: sin error; carpetas existen.

- [ ] **Step 2: Verificar que aún no existe el skill completo**

Run:

```powershell
Test-Path "skills/ojolegal-contract-risk-review/SKILL.md"
```

Expected: `False` (antes de Task 4).

- [ ] **Step 3: Escribir `references/anchoring-rules.md`**

Crear el archivo con exactamente este contenido:

```markdown
# Reglas de anclaje y límites

Leé y aplicá estas reglas en toda revisión. Si entran en conflicto con una petición del usuario, prevalecen estas reglas y el disclaimer.

## Anclaje al documento

1. Solo afirmá hechos que estén en el texto del contrato (o anexos que el usuario haya entregado como parte del mismo paquete).
2. Cada hallazgo `RED` o `YELLOW` debe incluir una **ancla**: cita breve entre comillas, o referencia a cláusula/sección/artículo visible en el texto.
3. Si no podés anclar un hallazgo, no lo emitas como `RED`/`YELLOW`. Marcá duda en "Preguntas abiertas" u omitilo.
4. Si el contrato es largo, revisá por bloques alineados al checklist; no inventes contenido de secciones no leídas.
5. No uses el archivo `examples/sample-findings.md` como si fuera el contrato del usuario.

## Incertidumbre

- Si el texto es ambiguo, ilegible, incompleto o faltan anexos: usá `N/A` o "no encontrado", bajá la confianza y listá qué falta.
- Preferí "no está en el documento" antes que rellenar con supuestos de mercado.

## Límites legales (obligatorio)

- Este skill **no** es asesoría legal ni dictamen.
- **No** afirmes el derecho de un país, la validez de una cláusula ni el resultado de un litigio.
- Si el usuario pregunta "¿es legal en [país]?": decliná el consejo jurisdiccional; como máximo reportá qué dice el propio contrato sobre ley aplicable y foro.
- Los redlines son **sugerencias de negociación en lenguaje contractual**, no normas ni precedentes.
- No pidas API keys ni credenciales al usuario. Si hay tools de Agensi, usalas solo con las keys de la plataforma.

## Tono

- Español, preciso, profesional y conciso.
- No dramatizar; no inventar urgencia.
- Separá claramente: hecho del contrato vs. observación de riesgo vs. sugerencia de redacción.
```

- [ ] **Step 4: Verificar archivo**

Run:

```powershell
Get-Item "skills/ojolegal-contract-risk-review/references/anchoring-rules.md" |
  Select-Object FullName, Length
Select-String -Path "skills/ojolegal-contract-risk-review/references/anchoring-rules.md" -Pattern "no es asesoría legal" -SimpleMatch
```

Expected: `Length` > 0; al menos un match de la frase del disclaimer.

- [ ] **Step 5: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/references/anchoring-rules.md
git commit -m "feat: anadir reglas de anclaje del skill Agensi de contratos"
```

---

### Task 2: Checklist de riesgos

**Files:**
- Create: `skills/ojolegal-contract-risk-review/references/risk-checklist.md`

**Interfaces:**
- Consumes: categorías MVP de la spec §4
- Produces: checklist que el agente recorre en el paso 4 del flujo; ids de categoría estables para el semáforo

- [ ] **Step 1: Confirmar que aún no existe el checklist**

Run:

```powershell
Test-Path "skills/ojolegal-contract-risk-review/references/risk-checklist.md"
```

Expected: `False`

- [ ] **Step 2: Escribir `references/risk-checklist.md`**

Crear el archivo con este contenido:

```markdown
# Checklist de riesgos contractuales (comercial genérico)

Usá estas categorías en orden. Para cada una asigná `RED` | `YELLOW` | `GREEN` | `N/A` según `templates/review-report.md` y las reglas de `anchoring-rules.md`.

Leyenda rápida:
- `RED`: desequilibrio grave, silencio peligroso, o carga unilateral clara **con ancla**.
- `YELLOW`: ambiguo, incompleto o mejorable; riesgo moderado **con ancla** o duda fundada.
- `GREEN`: punto cubierto de forma razonable en el texto (sin celebrar “legalidad”).
- `N/A`: no aplica al tipo de contrato o no hay base en el texto para opinar.

## 1. objeto_alcance — Objeto y alcance

- ¿Qué se obliga a entregar/hacer cada parte?
- ¿Hay exclusiones, supuestos o dependencias del cliente?
- ¿El alcance es medible o queda abierto (“lo necesario”, “mejores esfuerzos” sin definición)?

## 2. precio_pago — Precio y pago

- Monto, moneda, impuestos, ajustes, indexación.
- Plazos de pago, mora, intereses, retención.
- Condiciones para facturar o liberar pagos (hitos, aceptación).

## 3. plazo_renovacion — Plazo y renovación

- Vigencia, fecha de inicio/fin, prórroga automática.
- Plazo y forma de aviso para no renovar.
- Efectos al vencimiento (transición, devolución, continuidad de servicios).

## 4. responsabilidad — Limitación de responsabilidad

- Tope de responsabilidad (cap), exclusiones (lucro cesante, daños indirectos).
- ¿El tope es mutuo o solo favorece a una parte?
- Excepciones al tope (dolo, confidencialidad, IP, datos).

## 5. indemnidad — Indemnidad / hold harmless

- Quién indemniza a quién y por qué supuestos.
- Procedimiento de reclamo, control de defensa, liquidación.
- ¿Es unilateral sin correlato?

## 6. propiedad_intelectual — Propiedad intelectual

- Titularidad de preexistentes vs. entregables.
- Licencias (alcance, territorio, exclusividad, sublicencia).
- Materiales del cliente y restricciones de uso.

## 7. confidencialidad — Confidencialidad

- Definición de información confidencial y exclusiones.
- Plazo de vigencia de la obligación.
- Devolución/destrucción; excepciones legales.

## 8. terminacion — Terminación

- Terminación por conveniencia vs. causa.
- Preaviso, curación de incumplimientos.
- Efectos: pagos adeudados, transición, supervivencia de cláusulas.

## 9. exclusividad — Exclusividad y no competencia

- ¿Hay exclusividad? ¿Ámbito, territorio, duración?
- Penalidades o consecuencias por incumplimiento.
- Si no hay cláusula: `N/A` o `GREEN` según contexto (no inventar exclusividad).

## 10. datos_personales — Datos personales (si aplica)

- ¿Se tratan datos personales? Roles (responsable/encargado) si constan.
- Medidas de seguridad, subencargados, brechas, transferencia.
- Si el contrato no trata datos: `N/A`.

## 11. ley_foro — Ley aplicable y foro (solo como dato del contrato)

- Reportá **únicamente** lo que el texto diga sobre ley aplicable, jurisdicción o arbitraje.
- No opines si es “buena” o “válida” bajo el derecho de un país.
- Si no figura: `N/A` + pregunta abierta.

## Tras recorrer el checklist

1. Consolidá el semáforo (una fila por categoría 1–11).
2. Listá flags anclados (priorizá `RED` luego `YELLOW`).
3. Proponé redlines solo donde haya hallazgo anclado o silencio material.
4. Completá preguntas abiertas (anexos faltantes, definiciones ausentes, rol del usuario si hace falta).
```

- [ ] **Step 3: Verificar ids de categoría**

Run:

```powershell
$required = @(
  "objeto_alcance","precio_pago","plazo_renovacion","responsabilidad","indemnidad",
  "propiedad_intelectual","confidencialidad","terminacion","exclusividad",
  "datos_personales","ley_foro"
)
$content = Get-Content "skills/ojolegal-contract-risk-review/references/risk-checklist.md" -Raw
$missing = $required | Where-Object { $content -notmatch [regex]::Escape($_) }
if ($missing) { "MISSING: $($missing -join ', ')"; exit 1 } else { "OK: 11 categorias" }
```

Expected: `OK: 11 categorias`

- [ ] **Step 4: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/references/risk-checklist.md
git commit -m "feat: anadir checklist de riesgos del skill Agensi"
```

---

### Task 3: Plantilla de informe

**Files:**
- Create: `skills/ojolegal-contract-risk-review/templates/review-report.md`

**Interfaces:**
- Consumes: outputs fijos de la spec §2; ids de categoría de Task 2
- Produces: plantilla que el agente debe rellenar al emitir el informe

- [ ] **Step 1: Escribir `templates/review-report.md`**

Crear el archivo con este contenido:

```markdown
# Plantilla de informe — revisión de riesgos contractuales

El agente debe emitir el informe final **en este orden y con estos encabezados**. Reemplazá los placeholders; no borres secciones.

---

## 1. Disclaimer

Este informe es una ayuda de revisión comercial basada en el texto suministrado. **No constituye asesoría legal**, dictamen ni opinión sobre la validez o eficacia de cláusulas bajo el derecho de ningún país. No reemplaza la revisión por un profesional habilitado. Puede haber omisiones; la ausencia de un flag no implica que no existan riesgos.

Metadatos de la revisión:
- Archivo / origen: `[nombre o "texto pegado"]`
- Rol declarado del usuario: `[rol o "no declarado"]`
- Tipo de contrato (si se identifica): `[tipo o "no claro"]`
- Limitaciones de lectura: `[ninguna | OCR pobre | anexos faltantes | …]`

## 2. Resumen ejecutivo

Escribí 5–8 frases máximo:
- Qué contrato parece ser y entre quiénes (si consta).
- 2–4 riesgos principales (solo anclados).
- Qué falta para una revisión más fiable.

## 3. Semáforo por categoría

| ID | Categoría | Semáforo | Nota breve (máx. 1 frase) |
|----|-----------|----------|---------------------------|
| objeto_alcance | Objeto y alcance | `RED\|YELLOW\|GREEN\|N/A` | |
| precio_pago | Precio y pago | `RED\|YELLOW\|GREEN\|N/A` | |
| plazo_renovacion | Plazo y renovación | `RED\|YELLOW\|GREEN\|N/A` | |
| responsabilidad | Responsabilidad | `RED\|YELLOW\|GREEN\|N/A` | |
| indemnidad | Indemnidad | `RED\|YELLOW\|GREEN\|N/A` | |
| propiedad_intelectual | Propiedad intelectual | `RED\|YELLOW\|GREEN\|N/A` | |
| confidencialidad | Confidencialidad | `RED\|YELLOW\|GREEN\|N/A` | |
| terminacion | Terminación | `RED\|YELLOW\|GREEN\|N/A` | |
| exclusividad | Exclusividad | `RED\|YELLOW\|GREEN\|N/A` | |
| datos_personales | Datos personales | `RED\|YELLOW\|GREEN\|N/A` | |
| ley_foro | Ley aplicable y foro (dato del contrato) | `RED\|YELLOW\|GREEN\|N/A` | |

## 4. Flags

Para cada flag (priorizá RED, luego YELLOW):

### Flag `[n]` — `[RED|YELLOW]` — `[id_categoria]`

- **Hallazgo:** …
- **Ancla:** `"cita breve"` o `Cláusula/sección X`
- **Por qué importa (comercial):** … (sin afirmar ilegalidad)
- **Confianza:** alta | media | baja

Si no hay flags: escribir “Sin flags RED/YELLOW anclados; ver semáforo y preguntas abiertas.”

## 5. Redlines sugeridos

Solo donde haya flag anclado o silencio material. Formato:

### Redline `[n]` — `[id_categoria]`

- **Problema:** …
- **Texto sugerido (negociable):**  
  > …
- **Nota:** sugerencia de redacción; no es norma legal.

Si no hay redlines: “Ninguno propuesto con la información disponible.”

## 6. Preguntas abiertas

Lista numerada de datos faltantes, anexos no entregados, ambigüedades y aclaraciones de rol/negocio necesarias antes de endurecer el semáforo.
```

- [ ] **Step 2: Verificar secciones obligatorias**

Run:

```powershell
$sections = @(
  "## 1. Disclaimer",
  "## 2. Resumen ejecutivo",
  "## 3. Semáforo por categoría",
  "## 4. Flags",
  "## 5. Redlines sugeridos",
  "## 6. Preguntas abiertas"
)
$content = Get-Content "skills/ojolegal-contract-risk-review/templates/review-report.md" -Raw
$missing = $sections | Where-Object { $content -notlike "*$_*" }
if ($missing) { "MISSING:`n$($missing -join "`n")"; exit 1 } else { "OK: 6 secciones" }
```

Expected: `OK: 6 secciones`

- [ ] **Step 3: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/templates/review-report.md
git commit -m "feat: anadir plantilla de informe del skill Agensi"
```

---

### Task 4: `SKILL.md` (instrucciones del agente)

**Files:**
- Create: `skills/ojolegal-contract-risk-review/SKILL.md`

**Interfaces:**
- Consumes: `references/anchoring-rules.md`, `references/risk-checklist.md`, `templates/review-report.md`
- Produces: skill Agensi con frontmatter `name` + `description` y flujo one-shot ejecutable sin backend OjoLegal

- [ ] **Step 1: Escribir `SKILL.md`**

Crear el archivo con este contenido:

```markdown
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
```

- [ ] **Step 2: Verificar frontmatter y prohibiciones**

Run:

```powershell
$skill = Get-Content "skills/ojolegal-contract-risk-review/SKILL.md" -Raw
$checks = @(
  @{ Name = "name"; Ok = $skill -match '(?m)^name:\s*ojolegal-contract-risk-review\s*$' },
  @{ Name = "description"; Ok = $skill -match '(?m)^description:' },
  @{ Name = "no localhost url"; Ok = $skill -notmatch 'localhost:\d+|http://localhost' },
  @{ Name = "anchoring ref"; Ok = $skill -match 'anchoring-rules\.md' },
  @{ Name = "checklist ref"; Ok = $skill -match 'risk-checklist\.md' },
  @{ Name = "template ref"; Ok = $skill -match 'review-report\.md' }
)
$checks | ForEach-Object { "{0}: {1}" -f $_.Name, $_.Ok }
if ($checks | Where-Object { -not $_.Ok }) { exit 1 }
```

Expected: todos `True`.

- [ ] **Step 3: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/SKILL.md
git commit -m "feat: anadir SKILL.md de revision contractual para Agensi"
```

---

### Task 5: Ejemplo sintético

**Files:**
- Create: `skills/ojolegal-contract-risk-review/examples/sample-findings.md`

**Interfaces:**
- Consumes: plantilla de Task 3 e ids de Task 2
- Produces: ejemplo de formato para agentes/compradores; claramente marcado como sintético

- [ ] **Step 1: Escribir `examples/sample-findings.md`**

Crear el archivo con este contenido (sintético; sin datos reales):

```markdown
# Ejemplo sintético de informe (NO es un contrato real)

**AVISO:** Este archivo ilustra el formato de salida. No lo uses como input ni como si describiera un cliente real.

Contrato ficticio de referencia: “Acuerdo de servicios de software entre ACME SaaS SpA y Cliente Demo Ltda.” (texto no incluido).

---

## 1. Disclaimer

Este informe es una ayuda de revisión comercial basada en el texto suministrado. **No constituye asesoría legal**… (aplicar texto completo de la plantilla en corridas reales).

Metadatos de la revisión:
- Archivo / origen: `ejemplo-sintetico.md` (ficticio)
- Rol declarado del usuario: cliente
- Tipo de contrato: servicios de software (SaaS)
- Limitaciones de lectura: ninguna (ejemplo)

## 2. Resumen ejecutivo

Acuerdo de servicios SaaS entre prestador y cliente. Los puntos más sensibles en el ejemplo son el tope de responsabilidad unilateral, la renovación automática con preaviso corto y la IP de desarrollos a favor exclusivo del prestador. Falta el anexo de niveles de servicio (SLA).

## 3. Semáforo por categoría

| ID | Categoría | Semáforo | Nota breve |
|----|-----------|----------|------------|
| objeto_alcance | Objeto y alcance | `YELLOW` | Alcance remite a SOW no adjunto |
| precio_pago | Precio y pago | `GREEN` | Honorarios mensuales y plazo de 30 días constan |
| plazo_renovacion | Plazo y renovación | `RED` | Renovación automática con 15 días de aviso |
| responsabilidad | Responsabilidad | `RED` | Cap solo a favor del prestador |
| indemnidad | Indemnidad | `YELLOW` | Indemnidad amplia del cliente sin correlato claro |
| propiedad_intelectual | Propiedad intelectual | `YELLOW` | Entregables quedan en el prestador |
| confidencialidad | Confidencialidad | `GREEN` | Plazo y exclusiones definidos |
| terminacion | Terminación | `YELLOW` | Por conveniencia solo del prestador |
| exclusividad | Exclusividad | `N/A` | No hay cláusula de exclusividad |
| datos_personales | Datos personales | `N/A` | No se describe tratamiento de datos |
| ley_foro | Ley aplicable y foro (dato del contrato) | `GREEN` | El texto indica ley y foro de Santiago; solo se reporta el dato |

## 4. Flags

### Flag 1 — `RED` — `plazo_renovacion`

- **Hallazgo:** Renovación automática anual si no hay aviso con 15 días de anticipación.
- **Ancla:** `Cláusula 9.2` — "se renovará automáticamente por períodos iguales salvo aviso fehaciente con al menos quince (15) días…"
- **Por qué importa (comercial):** Ventana corta para decidir no renovar.
- **Confianza:** alta

### Flag 2 — `RED` — `responsabilidad`

- **Hallazgo:** Límite de responsabilidad aplica solo a obligaciones del prestador y se cifra en 1 mes de honorarios.
- **Ancla:** `Cláusula 12.1`
- **Por qué importa (comercial):** Desequilibrio del riesgo económico.
- **Confianza:** alta

## 5. Redlines sugeridos

### Redline 1 — `plazo_renovacion`

- **Problema:** Preaviso de no renovación demasiado corto.
- **Texto sugerido (negociable):**  
  > La no renovación requerirá aviso fehaciente con al menos sesenta (60) días de anticipación al vencimiento del período entonces vigente.
- **Nota:** sugerencia de redacción; no es norma legal.

### Redline 2 — `responsabilidad`

- **Problema:** Cap unilateral y bajo.
- **Texto sugerido (negociable):**  
  > Salvo dolo o culpa grave, la responsabilidad agregada de cada parte en un año contractual no excederá el total de honorarios pagados en los doce (12) meses anteriores al reclamo, en términos recíprocos.
- **Nota:** sugerencia de redacción; no es norma legal.

## 6. Preguntas abiertas

1. ¿Dónde está el SOW / Anexo de alcance mencionado en la cláusula 2?
2. ¿El cliente trata datos personales de terceros en la plataforma? Si sí, hace falta DPA.
3. ¿El rol a proteger es solo “cliente” o también afiliadas?
```

- [ ] **Step 2: Verificar aviso sintético y ausencia de PII obvia**

Run:

```powershell
$ex = Get-Content "skills/ojolegal-contract-risk-review/examples/sample-findings.md" -Raw
if ($ex -notmatch 'NO es un contrato real') { "Falta aviso sintetico"; exit 1 }
if ($ex -match '@[a-z0-9.-]+\.[a-z]{2,}') { "Posible email real"; exit 1 }
"OK: ejemplo sintetico"
```

Expected: `OK: ejemplo sintetico`

- [ ] **Step 3: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/examples/sample-findings.md
git commit -m "docs: anadir ejemplo sintetico del informe del skill Agensi"
```

---

### Task 6: README de empaquetado

**Files:**
- Create: `skills/ojolegal-contract-risk-review/README.md`

**Interfaces:**
- Consumes: estructura final del skill
- Produces: instrucciones humanas para ZIP/listing Agensi y gap app vs skill

- [ ] **Step 1: Escribir `README.md`**

Crear el archivo con este contenido:

```markdown
# ojolegal-contract-risk-review

Skill portable para Agensi: revisión one-shot de riesgos en contratos comerciales (español, LATAM genérico).

## Relación con la app OjoLegal

| App OjoLegal (este monorepo) | Este skill |
|------------------------------|------------|
| Spring Boot + Angular + Ollama | Markdown para agentes |
| PDF → embeddings → RAG Q&A | Checklist + informe estructurado |
| Corre en tu máquina | Corre en el agente del comprador |

**No subas** el monorepo completo a Agensi. Solo el ZIP de esta carpeta.

## Contenido del paquete

- `SKILL.md` — instrucciones del agente
- `references/` — anclaje + checklist
- `templates/` — informe de salida
- `examples/` — ejemplo sintético de formato

## Empaquetar para Agensi

Desde la raíz del repo (PowerShell):

```powershell
$src = "skills/ojolegal-contract-risk-review"
$zip = "skills/ojolegal-contract-risk-review.zip"
if (Test-Path $zip) { Remove-Item $zip }
Compress-Archive -Path "$src\*" -DestinationPath $zip
```

Subí el ZIP en Creator Dashboard → Submit a Skill. Listing sugerido: free al inicio.

## Listing (borrador)

- **Nombre:** Revisión estructurada de riesgos en contratos comerciales
- **Qué hace:** resumen, semáforo, flags citados, redlines, disclaimers
- **Qué no hace:** asesoría legal, dictamen por país, chat legal genérico

## Prueba local rápida

1. Abrí un agente (Cursor/Claude) con esta carpeta disponible como skill.
2. Pegá un contrato de prueba no sensible o un PDF de ejemplo propio.
3. Pedí: “Usá ojolegal-contract-risk-review y generá el informe completo.”
4. Verificá las 6 secciones y anclas en cada RED/YELLOW.
```

- [ ] **Step 2: Verificar que el README no invita a subir el monorepo**

Run:

```powershell
$r = Get-Content "skills/ojolegal-contract-risk-review/README.md" -Raw
if ($r -notmatch 'No subas') { "Falta advertencia"; exit 1 }
if ($r -notmatch 'Compress-Archive') { "Falta comando ZIP"; exit 1 }
"OK: README"
```

Expected: `OK: README`

- [ ] **Step 3: Commit**

```powershell
git add skills/ojolegal-contract-risk-review/README.md
git commit -m "docs: explicar empaquetado Agensi del skill de contratos"
```

---

### Task 7: Verificación de humo del paquete completo

**Files:**
- Test: estructura bajo `skills/ojolegal-contract-risk-review/`
- Create (efímero): `skills/ojolegal-contract-risk-review.zip` (opcional; puede borrarse tras verificar)
- Modify: ninguno de Java/Angular

**Interfaces:**
- Consumes: todos los artefactos de Tasks 1–6
- Produces: confirmación de paquete listable; ZIP de prueba opcional

- [ ] **Step 1: Checklist estructural**

Run:

```powershell
$root = "skills/ojolegal-contract-risk-review"
$requiredFiles = @(
  "$root/SKILL.md",
  "$root/README.md",
  "$root/references/anchoring-rules.md",
  "$root/references/risk-checklist.md",
  "$root/templates/review-report.md",
  "$root/examples/sample-findings.md"
)
$missing = $requiredFiles | Where-Object { -not (Test-Path $_) }
if ($missing) { $missing; exit 1 }

# Sin binarios típicos rechazados por Agensi
$banned = Get-ChildItem $root -Recurse -File | Where-Object {
  $_.Extension -match '\.(exe|dll|jar|class|so|dylib|bin)$'
}
if ($banned) { $banned.FullName; exit 1 }

$skill = Get-Content "$root/SKILL.md" -Raw
if ($skill -notmatch '(?m)^name:\s*ojolegal-contract-risk-review') { "bad name"; exit 1 }
if ($skill -notmatch '(?m)^description:') { "bad description"; exit 1 }

"SMOKE OK"
```

Expected: `SMOKE OK`

- [ ] **Step 2: Dry-run ZIP**

Run:

```powershell
$src = "skills/ojolegal-contract-risk-review"
$zip = "skills/ojolegal-contract-risk-review.zip"
if (Test-Path $zip) { Remove-Item $zip }
Compress-Archive -Path "$src\*" -DestinationPath $zip
Add-Type -AssemblyName System.IO.Compression.FileSystem
$entries = [System.IO.Compression.ZipFile]::OpenRead((Resolve-Path $zip)).Entries.FullName
[System.IO.Compression.ZipFile]::OpenRead((Resolve-Path $zip)).Dispose()
$entries
if ($entries -notcontains "SKILL.md" -and ($entries | Where-Object { $_ -match 'SKILL.md$' }).Count -eq 0) {
  "SKILL.md no esta en el ZIP"; exit 1
}
"ZIP OK ($((Get-Item $zip).Length) bytes)"
```

Expected: `ZIP OK (...)` y listado que incluya `SKILL.md` (posiblemente con prefijo de carpeta según `Compress-Archive`; si el ZIP envuelve mal, regenerá con:

```powershell
Compress-Archive -Path "$src\*" -DestinationPath $zip -Force
```

y confirmá que al menos un entry termina en `SKILL.md`).

- [ ] **Step 3: Revisión manual de humo (agente)**

Con el skill en contexto, pedí mentalmente o en el agente:

> Revisá este contrato de una línea: "Las Partes acuerdan servicios; el Prestador limita su responsabilidad a USD 1; renovación automática mensual sin aviso."

Expected: informe con 6 secciones; flags anclados a ese texto; disclaimer presente; sin invocar OjoLegal API.

- [ ] **Step 4: No commitear el ZIP**

Asegurate de que `skills/ojolegal-contract-risk-review.zip` **no** entre al commit (borralo o dejalo untracked).

```powershell
if (Test-Path "skills/ojolegal-contract-risk-review.zip") {
  Remove-Item "skills/ojolegal-contract-risk-review.zip"
}
git status
```

Expected: working tree limpio o solo cambios ya committeados del skill; sin `.zip` staged.

- [ ] **Step 5: Commit vacío no requerido**

Si Tasks 1–6 ya committearon todo y no hay cambios, no crear commit vacío. Si añadiste `.gitignore` para `*.zip` bajo `skills/`, committealo:

```powershell
# Solo si creaste entrada de gitignore
# git add .gitignore
# git commit -m "chore: ignorar ZIP local del skill Agensi"
```

Opcional recomendado — añadir a `.gitignore` del repo:

```
skills/*.zip
skills/**/*.zip
```

Si el `.gitignore` del repo aún no lo tiene, agregalo en este paso y committeá.

---

## Spec coverage (self-review)

| Spec | Task |
|------|------|
| Identidad, inputs/outputs, límites §2 | Tasks 3–4 |
| Gap app vs skill §3 | Task 6 README |
| Flujo one-shot §4 | Task 4 SKILL.md |
| Categorías checklist §4 | Task 2 |
| Estructura de archivos §5 | Tasks 1–6 |
| Tools Agensi opcionales §5 | Task 4 |
| Mapeo método OjoLegal §6 | Tasks 1 y 4 (anclaje, validación, fuentes) |
| Criterios Agensi §7 | Tasks 4 y 7 |
| Edge cases §8 | Tasks 1 y 4 |
| No-goals §9 | Tasks 4, 6, 7 (sin monorepo/binarios/PII) |
| Éxito MVP §10 | Task 7 smoke |

## Placeholder scan

Sin TBD/TODO en pasos; contenidos de archivo incluidos verbatim.

---

## Execution handoff

Plan listo en `docs/superpowers/plans/2026-12-07-ojolegal-agensi-skill.md`.

**Opciones de ejecución:**

1. **Subagent-Driven (recomendado)** — un subagente por task, review entre tasks  
2. **Inline Execution** — ejecutar las tasks en esta sesión con checkpoints  

¿Cuál preferís?
