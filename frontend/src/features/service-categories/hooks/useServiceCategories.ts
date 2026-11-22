import { useQuery } from '@tanstack/react-query';
import { getServiceCategories } from '@/features/service-categories/api/service-categories.service';

export const SERVICE_CATEGORIES_QUERY_KEY = ['service-categories'];

export const useServiceCategories = () =>
  useQuery({ queryKey: SERVICE_CATEGORIES_QUERY_KEY, queryFn: getServiceCategories, retry: false });
