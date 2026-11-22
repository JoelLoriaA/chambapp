import { useMutation, useQueryClient } from '@tanstack/react-query';
import { hireProvider } from '@/features/service-hiring/api/service-hiring.service';
import type { HireProviderRequest } from '@/features/service-hiring/types/service-hiring.types';

export const useHireProvider = (requestId: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: HireProviderRequest) => hireProvider(requestId, request),
    onSuccess: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: ['service-requests'] }),
        queryClient.invalidateQueries({ queryKey: ['services'] }),
      ]);
    },
  });
};
