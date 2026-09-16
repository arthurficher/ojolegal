export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api/v1',
  /** Timeout HTTP para consultas RAG (Ollama local puede tardar). */
  queryTimeoutMs: 300_000,
};
