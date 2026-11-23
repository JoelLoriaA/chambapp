import { useQuery } from '@tanstack/react-query';
import { getProviderProfile } from '@/features/provider-profile/api/provider-profile.service';

export const useProviderProfile = () =>
  useQuery({ queryKey: ['provider-profile'], queryFn: getProviderProfile, retry: false });
