import { doGet, doPut } from '@/services/http.service';
import type {
  PendingProviderProfile,
  ProviderProfileDetail,
  RejectProviderProfileRequest,
} from '@/features/provider-verification/types/provider-verification.types';

const PROVIDER_PROFILES_URL = '/api/private/admin/provider-profiles';

export const getPendingProviderProfiles = (): Promise<PendingProviderProfile[]> =>
  doGet<PendingProviderProfile[]>(PROVIDER_PROFILES_URL);

export const getProviderProfileDetail = (id: string): Promise<ProviderProfileDetail> =>
  doGet<ProviderProfileDetail>(`${PROVIDER_PROFILES_URL}/${id}`);

export const approveProviderProfile = (id: string): Promise<ProviderProfileDetail> =>
  doPut<ProviderProfileDetail>(`${PROVIDER_PROFILES_URL}/${id}/approval`);

export const rejectProviderProfile = (
  id: string,
  request: RejectProviderProfileRequest,
): Promise<ProviderProfileDetail> =>
  doPut<ProviderProfileDetail>(`${PROVIDER_PROFILES_URL}/${id}/rejection`, request);
