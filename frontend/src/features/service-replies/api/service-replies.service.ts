import { doGet, doPost } from '@/services/http.service';
import type {
  AvailableServiceRequest,
  AvailableServiceRequestDetail,
  ProviderReply,
  ReplyToRequestRequest,
} from '@/features/service-replies/types/service-replies.types';

const PROVIDER_SERVICE_REQUESTS_URL = '/api/private/service-provider/service-requests';

export const getAvailableServiceRequests = (): Promise<AvailableServiceRequest[]> =>
  doGet<AvailableServiceRequest[]>(PROVIDER_SERVICE_REQUESTS_URL);

export const getAvailableServiceRequest = (id: string): Promise<AvailableServiceRequestDetail> =>
  doGet<AvailableServiceRequestDetail>(`${PROVIDER_SERVICE_REQUESTS_URL}/${id}`);

export const replyToRequest = (id: string, request: ReplyToRequestRequest): Promise<ProviderReply> =>
  doPost<ProviderReply>(`${PROVIDER_SERVICE_REQUESTS_URL}/${id}/replies`, request);

export const dismissRequest = (id: string): Promise<void> =>
  doPost<void>(`${PROVIDER_SERVICE_REQUESTS_URL}/${id}/dismissals`, {});
