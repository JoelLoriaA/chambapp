import { useQuery } from '@tanstack/react-query';
import { getPendingProviderProfiles } from '@/features/provider-verification/api/provider-verification.service';

export const PENDING_PROVIDER_PROFILES_QUERY_KEY = ['pending-provider-profiles'];

export const usePendingProviderProfiles = () =>
  useQuery({
    queryKey: PENDING_PROVIDER_PROFILES_QUERY_KEY,
    queryFn: getPendingProviderProfiles,
    retry: false,
  });
