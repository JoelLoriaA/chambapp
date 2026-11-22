import { useQuery } from '@tanstack/react-query';
import { getActiveServiceCategories } from '@/features/service-requests/api/service-requests.service';

export const useActiveServiceCategories = () =>
  useQuery({ queryKey: ['service-categories', 'client'], queryFn: getActiveServiceCategories });
