import { useQuery } from '@tanstack/react-query';
import { getProviderServices } from '@/features/service-hiring/api/service-hiring.service';

const PROVIDER_SERVICES_REFETCH_INTERVAL_MS = 5000;

// This list is the provider's notice of a hire (decision 4e of #34): it refreshes itself.
export const useProviderServices = () =>
  useQuery({
    queryKey: ['services', 'provider'],
    queryFn: getProviderServices,
    refetchInterval: PROVIDER_SERVICES_REFETCH_INTERVAL_MS,
  });
