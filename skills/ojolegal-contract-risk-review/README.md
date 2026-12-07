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

Agensi espera rutas portables en el ZIP. Si las entradas muestran separadores `\`, volvé a empaquetar asegurando que `SKILL.md` quede en la raíz del ZIP y que las rutas anidadas usen `/` cuando sea posible.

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
