import axios from 'axios';
import type { ErrorResponse } from '@/services/api.types';

export const obtenerMensajeDeError = (error: unknown): string => {
  if (axios.isAxiosError<ErrorResponse>(error)) {
    if (!error.response) {
      return 'No se pudo conectar con el servidor';
    }
    if (error.response.data?.message) {
      return error.response.data.message;
    }
  }
  return 'Ocurrió un error inesperado';
};
