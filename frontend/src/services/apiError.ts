import axios from 'axios';
import type { ErrorResponse } from '@/services/api.types';

const PLACEHOLDER = /\{(\d+)\}/g;

const formatMessage = (template: string, params: readonly string[]): string =>
  template.replace(PLACEHOLDER, (placeholder: string, index: string): string => {
    const value = params[Number(index)];
    return value ?? placeholder;
  });

// Returns the backend ErrorResponse when the error carries one, so a caller can read code and params.
export const getErrorResponse = (error: unknown): ErrorResponse | null => {
  if (axios.isAxiosError<ErrorResponse>(error) && error.response?.data?.message) {
    return error.response.data;
  }
  return null;
};

export const getErrorMessage = (error: unknown): string => {
  if (axios.isAxiosError<ErrorResponse>(error)) {
    if (!error.response) {
      return 'No se pudo conectar con el servidor';
    }
    const data = error.response.data;
    if (data?.message) {
      return formatMessage(data.message, data.params ?? []);
    }
  }
  return 'Ocurrió un error inesperado';
};
