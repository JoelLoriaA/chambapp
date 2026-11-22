import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createServiceRequest } from '@/features/service-requests/api/service-requests.service';

export const useCreateServiceRequest = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: createServiceRequest,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['service-requests'] }),
  });
};
