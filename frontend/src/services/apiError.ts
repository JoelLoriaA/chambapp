import axios from 'axios';
import type { ErrorResponse } from '@/services/api.types';

// Returns the backend ErrorResponse when the error carries one, so a caller can read code and params.
export const getErrorResponse = (error: unknown): ErrorResponse | null => {
  if (axios.isAxiosError<ErrorResponse>(error) && error.response?.data?.message) {
    return error.response.data;
  }
  return null;
};

export const getErrorMessage = (error: unknown): string => {
  if (axios.isAxiosError<ErrorResponse>(error) && !error.response) {
    return 'No se pudo conectar con el servidor';
  }
  return getErrorResponse(error)?.message ?? 'Ocurrió un error inesperado';
};
