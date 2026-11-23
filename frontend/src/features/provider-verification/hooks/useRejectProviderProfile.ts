import { useMutation, useQueryClient } from '@tanstack/react-query';
import { rejectProviderProfile } from '@/features/provider-verification/api/provider-verification.service';
import { PENDING_PROVIDER_PROFILES_QUERY_KEY } from '@/features/provider-verification/hooks/usePendingProviderProfiles';
import { providerProfileQueryKey } from '@/features/provider-verification/hooks/useProviderProfileDetail';
import type { RejectProviderProfileRequest } from '@/features/provider-verification/types/provider-verification.types';

export const useRejectProviderProfile = (id: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: RejectProviderProfileRequest) => rejectProviderProfile(id, request),
    // Same as the approval: the list is refetched before the page goes back to it.
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({
          queryKey: PENDING_PROVIDER_PROFILES_QUERY_KEY,
          refetchType: 'all',
        }),
        queryClient.invalidateQueries({ queryKey: providerProfileQueryKey(id) }),
      ]);
    },
  });
};
