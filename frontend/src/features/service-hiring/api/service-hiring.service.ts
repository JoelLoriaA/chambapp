import { doGet, doPost } from '@/services/http.service';
import type {
  ClientService,
  HireProviderRequest,
  HireProviderResponse,
  ProviderService,
  ServiceRequestReplies,
} from '@/features/service-hiring/types/service-hiring.types';

const CLIENT_SERVICE_REQUESTS_URL = '/api/private/client/service-requests';

export const getServiceRequestReplies = (requestId: string): Promise<ServiceRequestReplies> =>
  doGet<ServiceRequestReplies>(`${CLIENT_SERVICE_REQUESTS_URL}/${requestId}/replies`);

export const hireProvider = (
  requestId: string,
  request: HireProviderRequest,
): Promise<HireProviderResponse> =>
  doPost<HireProviderResponse>(`${CLIENT_SERVICE_REQUESTS_URL}/${requestId}/hire`, request);

export const getClientServices = (): Promise<ClientService[]> =>
  doGet<ClientService[]>('/api/private/client/services');

export const getProviderServices = (): Promise<ProviderService[]> =>
  doGet<ProviderService[]>('/api/private/service-provider/services');
