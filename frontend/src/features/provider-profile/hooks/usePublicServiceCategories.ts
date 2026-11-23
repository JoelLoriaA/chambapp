import { useQuery } from '@tanstack/react-query';
import { getPublicServiceCategories } from '@/features/provider-profile/api/provider-profile.service';

export const usePublicServiceCategories = () =>
  useQuery({ queryKey: ['public-service-categories'], queryFn: getPublicServiceCategories });
