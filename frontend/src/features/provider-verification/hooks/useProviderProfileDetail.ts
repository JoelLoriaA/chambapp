import { useQuery } from '@tanstack/react-query';
import { getProviderProfileDetail } from '@/features/provider-verification/api/provider-verification.service';

export const providerProfileQueryKey = (id: string) => ['provider-profile', id];

export const useProviderProfileDetail = (id: string) =>
  useQuery({
    queryKey: providerProfileQueryKey(id),
    queryFn: () => getProviderProfileDetail(id),
    retry: false,
  });
