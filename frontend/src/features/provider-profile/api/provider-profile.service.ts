import { doGet, doPost } from '@/services/http.service';
import type {
  ProviderProfile,
  Province,
  PublicServiceCategory,
  RegisterServiceProviderRequest,
  RegisterServiceProviderResponse,
} from '@/features/provider-profile/types/provider-profile.types';

export const registerServiceProvider = (
  request: RegisterServiceProviderRequest,
): Promise<RegisterServiceProviderResponse> =>
  doPost<RegisterServiceProviderResponse>('/api/public/auth/register/service-provider', request);

export const getPublicServiceCategories = (): Promise<PublicServiceCategory[]> =>
  doGet<PublicServiceCategory[]>('/api/public/service-categories');

// Own copy: a feature imports from no other feature.
export const getProvinces = (): Promise<Province[]> => doGet<Province[]>('/api/public/provinces');

export const getProviderProfile = (): Promise<ProviderProfile> =>
  doGet<ProviderProfile>('/api/private/service-provider/profile');
