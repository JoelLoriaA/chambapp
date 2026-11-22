import type { RequestStatus } from '@/features/service-requests/types/service-requests.types';

export const REQUEST_STATUS_LABELS: Record<RequestStatus, string> = {
  PENDING: 'Pendiente',
  CANCELLED: 'Cancelada',
  HIRED: 'Contratada',
};
