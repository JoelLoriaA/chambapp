import { useQuery } from '@tanstack/react-query';
import { getAvailableServiceRequest } from '@/features/service-replies/api/service-replies.service';

export const useAvailableServiceRequest = (id: string) =>
  useQuery({
    queryKey: ['available-requests', id],
    queryFn: () => getAvailableServiceRequest(id),
    retry: false,
  });
