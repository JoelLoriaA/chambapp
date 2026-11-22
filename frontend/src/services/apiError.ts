import axios from 'axios';
import type { ErrorResponse } from '@/services/api.types';

const PLACEHOLDER = /\{(\d+)\}/g;

const formatMessage = (template: string, params: readonly string[]): string =>
  template.replace(PLACEHOLDER, (placeholder: string, index: string): string => {
    const value = params[Number(index)];
    return value ?? placeholder;
  });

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
