import type { ServiceStatus } from '@/utils/serviceStatus';

export type ServicePerspective = 'client' | 'provider';

export interface ServiceTracking {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  finalFee: number;
  status: ServiceStatus;
  allowedNextStatus: ServiceStatus | null;
  clientEmail: string | null;
  providerEmail: string;
  addressDetail: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateServiceStatusRequest {
  targetStatus: ServiceStatus;
}

export interface UpdateServiceStatusResponse {
  id: string;
  requestNumber: string;
  previousStatus: ServiceStatus;
  currentStatus: ServiceStatus;
  updatedAt: string;
}
