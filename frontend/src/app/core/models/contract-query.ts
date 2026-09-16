export interface ContractQueryRequest {
  question: string;
  documentId?: string | null;
}

export interface ContractQueryResponse {
  question: string;
  answer: string;
  retrievedChunkCount: number;
  sourcePreviews: string[];
  documentIdFilter: string | null;
  answeredAt: string;
}
