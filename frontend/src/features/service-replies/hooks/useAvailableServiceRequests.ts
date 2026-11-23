import { useQuery } from '@tanstack/react-query';
import { getAvailableServiceRequests } from '@/features/service-replies/api/service-replies.service';

const AVAILABLE_REQUESTS_REFETCH_INTERVAL_MS = 5000;

export const useAvailableServiceRequests = () =>
  useQuery({
    queryKey: ['available-requests'],
    queryFn: getAvailableServiceRequests,
    refetchInterval: AVAILABLE_REQUESTS_REFETCH_INTERVAL_MS,
  });
