import { useMutation, useQueryClient } from '@tanstack/react-query';
import { cancelServiceRequest } from '@/features/service-requests/api/service-requests.service';

export const useCancelServiceRequest = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: cancelServiceRequest,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['service-requests'] }),
  });
};
