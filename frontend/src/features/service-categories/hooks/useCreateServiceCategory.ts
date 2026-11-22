import { useMutation, useQueryClient } from '@tanstack/react-query';
import { createServiceCategory } from '@/features/service-categories/api/service-categories.service';
import { SERVICE_CATEGORIES_QUERY_KEY } from '@/features/service-categories/hooks/useServiceCategories';

export const useCreateServiceCategory = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: createServiceCategory,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: SERVICE_CATEGORIES_QUERY_KEY }),
  });
};
