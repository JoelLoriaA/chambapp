import { useMutation, useQueryClient } from '@tanstack/react-query';
import { replyToRequest } from '@/features/service-replies/api/service-replies.service';
import type { ReplyToRequestRequest } from '@/features/service-replies/types/service-replies.types';

export const useReplyToRequest = (id: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (request: ReplyToRequestRequest) => replyToRequest(id, request),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ['available-requests'] });
    },
  });
};
