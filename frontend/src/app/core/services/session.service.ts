import { Injectable, signal } from '@angular/core';

import { DocumentUploadResponse } from '../models/document-upload-response';

/**
 * Estado de sesion del documento indexado (en memoria del backend).
 */
@Injectable({ providedIn: 'root' })
export class SessionService {
  readonly documentId = signal<string | null>(null);
  readonly fileName = signal<string | null>(null);
  readonly totalChunks = signal<number>(0);
  readonly chunkPreviews = signal<string[]>([]);
  readonly processedAt = signal<string | null>(null);

  setFromUpload(response: DocumentUploadResponse): void {
    this.documentId.set(response.documentId);
    this.fileName.set(response.fileName);
    this.totalChunks.set(response.totalChunks);
    this.chunkPreviews.set(response.chunkPreviews ?? []);
    this.processedAt.set(response.processedAt);
  }

  clear(): void {
    this.documentId.set(null);
    this.fileName.set(null);
    this.totalChunks.set(0);
    this.chunkPreviews.set([]);
    this.processedAt.set(null);
  }

  hasDocument(): boolean {
    return !!this.documentId();
  }
}
