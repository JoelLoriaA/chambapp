import { useQuery } from '@tanstack/react-query';
import { getClientServiceRequests } from '@/features/service-requests/api/service-requests.service';

export const useClientServiceRequests = () =>
  useQuery({ queryKey: ['service-requests'], queryFn: getClientServiceRequests });
