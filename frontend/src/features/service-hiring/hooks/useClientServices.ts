import { useQuery } from '@tanstack/react-query';
import { getClientServices } from '@/features/service-hiring/api/service-hiring.service';

// FR-007 of CU-05 (RF-06): the client sees a status change within 10 s, so the list refreshes every 5 s.
const CLIENT_SERVICES_REFETCH_INTERVAL_MS = 5000;

export const useClientServices = () =>
  useQuery({
    queryKey: ['services', 'client'],
    queryFn: getClientServices,
    refetchInterval: CLIENT_SERVICES_REFETCH_INTERVAL_MS,
  });
