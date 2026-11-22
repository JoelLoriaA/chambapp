import { useMutation, useQueryClient } from '@tanstack/react-query';
import { updateServiceStatus } from '@/features/services/api/services.service';
import { serviceTrackingQueryKey } from '@/features/services/hooks/useServiceTracking';
import type { ServiceStatus } from '@/utils/serviceStatus';

export const useUpdateServiceStatus = (id: string) => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (targetStatus: ServiceStatus) => updateServiceStatus(id, targetStatus),
    // Also on error: a 4010/4012/4013 means the screen was stale, so it reloads the real status.
    onSettled: async () => {
      await Promise.all([
        queryClient.invalidateQueries({ queryKey: serviceTrackingQueryKey(id) }),
        queryClient.invalidateQueries({ queryKey: ['services', 'provider'] }),
      ]);
    },
  });
};
