import { useQuery } from '@tanstack/react-query';
import axios from 'axios';
import {
  fetchClientServiceTracking,
  fetchProviderServiceTracking,
} from '@/features/services/api/services.service';
import type { ServicePerspective } from '@/features/services/types/services.types';

// RF-06 allows 10 s; the client polls every 5 s. The provider sees its own changes through
// the cache invalidation of useUpdateServiceStatus, so it does not poll.
const CLIENT_TRACKING_REFETCH_INTERVAL_MS = 5000;

export const serviceTrackingQueryKey = (id: string) => ['services', id, 'tracking'];

export const useServiceTracking = (perspective: ServicePerspective, id: string) =>
  useQuery({
    queryKey: serviceTrackingQueryKey(id),
    queryFn: () =>
      perspective === 'client' ? fetchClientServiceTracking(id) : fetchProviderServiceTracking(id),
    // No polling while the query is in error.
    refetchInterval: (query) =>
      perspective === 'client' && query.state.status !== 'error'
        ? CLIENT_TRACKING_REFETCH_INTERVAL_MS
        : false,
    // A 4xx answer is final; only network/5xx failures are retried.
    retry: (failureCount, error) => {
      if (axios.isAxiosError(error) && error.response && error.response.status < 500) {
        return false;
      }
      return failureCount < 3;
    },
  });
