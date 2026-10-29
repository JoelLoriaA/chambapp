export interface ErrorResponse {
  message: string;
  code: number;
  correlationId: string | null;
  params: string[];
}
