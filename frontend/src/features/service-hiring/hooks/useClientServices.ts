import { useQuery } from '@tanstack/react-query';
import { getClientServices } from '@/features/service-hiring/api/service-hiring.service';

export const useClientServices = () =>
  useQuery({ queryKey: ['services', 'client'], queryFn: getClientServices });
