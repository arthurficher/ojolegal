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
