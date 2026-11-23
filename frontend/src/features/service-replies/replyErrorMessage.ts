import axios from 'axios';
import type { ErrorResponse } from '@/services/api.types';
import { getErrorMessage } from '@/services/apiError';

const COLONES_FORMAT = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 0 });
const PLACEHOLDER = /\{(\d+)\}/g;
const WHOLE_NUMBER = /^\d+$/;

// The API sends the message with {0}, {1} placeholders and the values in `params`.
export const getReplyErrorMessage = (error: unknown): string => {
  const message = getErrorMessage(error);
  if (!axios.isAxiosError<ErrorResponse>(error)) {
    return message;
  }
  const params = error.response?.data?.params ?? [];
  return message.replace(PLACEHOLDER, (placeholder, index: string) => {
    const value = params[Number(index)];
    if (value === undefined) {
      return placeholder;
    }
    return WHOLE_NUMBER.test(value) ? COLONES_FORMAT.format(Number(value)) : value;
  });
};
