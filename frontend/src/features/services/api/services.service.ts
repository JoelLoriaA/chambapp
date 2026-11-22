import { doGet, doPatch } from '@/services/http.service';
import type {
  ServiceTracking,
  UpdateServiceStatusRequest,
  UpdateServiceStatusResponse,
} from '@/features/services/types/services.types';
import type { ServiceStatus } from '@/utils/serviceStatus';

const CLIENT_SERVICES_URL = '/api/private/client/services';
const PROVIDER_SERVICES_URL = '/api/private/service-provider/services';

export const fetchClientServiceTracking = (id: string): Promise<ServiceTracking> =>
  doGet<ServiceTracking>(`${CLIENT_SERVICES_URL}/${id}/tracking`);

export const fetchProviderServiceTracking = (id: string): Promise<ServiceTracking> =>
  doGet<ServiceTracking>(`${PROVIDER_SERVICES_URL}/${id}/tracking`);

export const updateServiceStatus = (
  id: string,
  targetStatus: ServiceStatus,
): Promise<UpdateServiceStatusResponse> => {
  const request: UpdateServiceStatusRequest = { targetStatus };
  return doPatch<UpdateServiceStatusResponse>(`${PROVIDER_SERVICES_URL}/${id}/status`, request);
};
