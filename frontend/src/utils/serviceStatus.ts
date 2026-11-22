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
