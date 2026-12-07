# Ejemplo sintético de informe (NO es un contrato real)

**AVISO:** Este archivo ilustra el formato de salida. No lo uses como input ni como si describiera un cliente real.

Contrato ficticio de referencia: “Acuerdo de servicios de software entre ACME SaaS SpA y Cliente Demo Ltda.” (texto no incluido).

---

## 1. Disclaimer

Este informe es una ayuda de revisión comercial basada en el texto suministrado. **No constituye asesoría legal**, dictamen ni opinión sobre la validez o eficacia de cláusulas bajo el derecho de ningún país. No reemplaza la revisión por un profesional habilitado. Puede haber omisiones; la ausencia de un flag no implica que no existan riesgos.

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

### Flag 3 — `YELLOW` — `objeto_alcance`

- **Hallazgo:** El alcance de los servicios se define por remisión a un SOW que no integra el texto.
- **Ancla:** `Cláusula 2.1` — "el alcance de los servicios será el descrito en el Statement of Work (SOW) que las partes suscriban por separado…"
- **Por qué importa (comercial):** Sin el anexo no queda acotado qué está incluido en el precio.
- **Confianza:** media

### Flag 4 — `YELLOW` — `indemnidad`

- **Hallazgo:** El cliente asume una indemnidad amplia frente a reclamos de terceros, sin correlato recíproco claro.
- **Ancla:** `Cláusula 13.1` — "el Cliente mantendrá indemne al Prestador frente a reclamos de terceros derivados del uso de la plataforma…"
- **Por qué importa (comercial):** Traslada al cliente riesgos que el texto no equilibra.
- **Confianza:** media

### Flag 5 — `YELLOW` — `propiedad_intelectual`

- **Hallazgo:** Configuraciones, desarrollos y entregables quedan en titularidad exclusiva del prestador.
- **Ancla:** `Cláusula 8.3` — "todo desarrollo, configuración y entregable será de propiedad exclusiva del Prestador…"
- **Por qué importa (comercial):** El cliente no retiene la IP de lo que paga a medida.
- **Confianza:** alta

### Flag 6 — `YELLOW` — `terminacion`

- **Hallazgo:** La terminación por conveniencia está prevista solo a favor del prestador.
- **Ancla:** `Cláusula 10.4` — "el Prestador podrá terminar este acuerdo por conveniencia mediante aviso escrito con treinta (30) días de anticipación…"
- **Por qué importa (comercial):** El cliente no tiene una salida simétrica antes del vencimiento.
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
