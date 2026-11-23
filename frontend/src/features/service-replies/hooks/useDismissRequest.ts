import { useMutation, useQueryClient } from '@tanstack/react-query';
import { dismissRequest } from '@/features/service-replies/api/service-replies.service';

export const useDismissRequest = (id: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => dismissRequest(id),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['available-requests'] });
    },
  });
};
