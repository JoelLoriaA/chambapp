import type { BadgeTone } from '@/components/Badge/Badge';

// Single definition of the service status, shared by service-hiring (CU-04) and services (CU-05).
// It lives in utils/ because a feature never imports from another feature.
export type ServiceStatus = 'CONFIRMED' | 'ON_THE_WAY' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';

export const SERVICE_STATUS_LABELS: Record<ServiceStatus, string> = {
  CONFIRMED: 'Confirmado',
  ON_THE_WAY: 'En camino',
  IN_PROGRESS: 'En ejecución',
  COMPLETED: 'Completado',
  CANCELLED: 'Cancelado',
};

// Color of the status badge, the same in every screen that shows a service.
export const SERVICE_STATUS_TONES: Record<ServiceStatus, BadgeTone> = {
  CONFIRMED: 'info',
  ON_THE_WAY: 'warning',
  IN_PROGRESS: 'warning',
  COMPLETED: 'success',
  CANCELLED: 'danger',
};
