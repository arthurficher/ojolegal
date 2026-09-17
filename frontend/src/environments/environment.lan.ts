export const environment = {
  production: false,
  /** Usa el hostname de la pagina (IP LAN de la notebook) para hablar con la API. */
  apiBaseUrl: `http://${globalThis.location?.hostname ?? 'localhost'}:8080/api/v1`,
  /** Timeout HTTP para consultas RAG (Ollama local puede tardar). */
  queryTimeoutMs: 300_000,
};
