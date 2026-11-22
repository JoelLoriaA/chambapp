import { useQuery } from '@tanstack/react-query';
import { getServiceRequestReplies } from '@/features/service-hiring/api/service-hiring.service';

const REPLIES_REFETCH_INTERVAL_MS = 5000;

export const useServiceRequestReplies = (requestId: string) =>
  useQuery({
    queryKey: ['service-requests', requestId, 'replies'],
    queryFn: () => getServiceRequestReplies(requestId),
    refetchInterval: REPLIES_REFETCH_INTERVAL_MS,
  });
