import { useMutation, useQueryClient } from '@tanstack/react-query';
import { deactivateServiceCategory } from '@/features/service-categories/api/service-categories.service';
import { SERVICE_CATEGORIES_QUERY_KEY } from '@/features/service-categories/hooks/useServiceCategories';

export const useDeactivateServiceCategory = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: deactivateServiceCategory,
    // The key is a prefix, so the active categories offered to clients (CU-01) are refreshed too.
    onSuccess: () => queryClient.invalidateQueries({ queryKey: SERVICE_CATEGORIES_QUERY_KEY }),
  });
};
