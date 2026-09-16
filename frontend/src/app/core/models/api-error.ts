export interface ApiErrorBody {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
}

export function extractApiErrorMessage(error: unknown, fallback: string): string {
  if (!error || typeof error !== 'object') {
    return fallback;
  }

  const httpError = error as { error?: ApiErrorBody | string; message?: string; status?: number };
  if (httpError.error && typeof httpError.error === 'object' && httpError.error.message) {
    return httpError.error.message;
  }
  if (typeof httpError.error === 'string' && httpError.error.trim()) {
    return httpError.error;
  }
  if (httpError.message) {
    return httpError.message;
  }
  return fallback;
}
