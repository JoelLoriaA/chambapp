import { doGet, doPost } from '@/services/http.service';
import type {
  ActiveServiceCategory,
  CreateServiceRequestRequest,
  Province,
  ServiceRequestResponse,
} from '@/features/service-requests/types/service-requests.types';

const CLIENT_SERVICE_REQUESTS_URL = '/api/private/client/service-requests';

export const getActiveServiceCategories = (): Promise<ActiveServiceCategory[]> =>
  doGet<ActiveServiceCategory[]>('/api/private/client/service-categories');

export const getProvinces = (): Promise<Province[]> => doGet<Province[]>('/api/public/provinces');

export const createServiceRequest = (
  request: CreateServiceRequestRequest,
): Promise<ServiceRequestResponse> =>
  doPost<ServiceRequestResponse>(CLIENT_SERVICE_REQUESTS_URL, request);

export const getClientServiceRequests = (): Promise<ServiceRequestResponse[]> =>
  doGet<ServiceRequestResponse[]>(CLIENT_SERVICE_REQUESTS_URL);

export const cancelServiceRequest = (id: string): Promise<ServiceRequestResponse> =>
  doPost<ServiceRequestResponse>(`${CLIENT_SERVICE_REQUESTS_URL}/${id}/cancel`, {});
