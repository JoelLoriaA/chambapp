import { useMutation, useQueryClient } from '@tanstack/react-query';
import { approveProviderProfile } from '@/features/provider-verification/api/provider-verification.service';
import { PENDING_PROVIDER_PROFILES_QUERY_KEY } from '@/features/provider-verification/hooks/usePendingProviderProfiles';
import { providerProfileQueryKey } from '@/features/provider-verification/hooks/useProviderProfileDetail';

export const useApproveProviderProfile = (id: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => approveProviderProfile(id),
    // The list is not mounted on the review page, so it is refetched anyway ('all'):
    // the page goes back to it after the decision and must not show the decided profile.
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
