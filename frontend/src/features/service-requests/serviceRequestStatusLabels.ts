import type { BadgeTone } from '@/components/Badge/Badge';
import type { RequestStatus } from '@/features/service-requests/types/service-requests.types';

export const REQUEST_STATUS_LABELS: Record<RequestStatus, string> = {
  PENDING: 'Pendiente',
  CANCELLED: 'Cancelada',
  HIRED: 'Contratada',
};

// Color of the request status badge.
export const REQUEST_STATUS_TONES: Record<RequestStatus, BadgeTone> = {
  PENDING: 'warning',
  HIRED: 'success',
  CANCELLED: 'danger',
};
