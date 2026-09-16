export interface DocumentUploadResponse {
  documentId: string;
  fileName: string;
  fileSizeBytes: number;
  totalChunks: number;
  chunkPreviews: string[];
  processedAt: string;
  status: string;
}
