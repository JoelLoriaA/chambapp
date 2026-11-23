import { useQuery } from '@tanstack/react-query';
import { getProvinces } from '@/features/provider-profile/api/provider-profile.service';

export const usePublicProvinces = () =>
  useQuery({ queryKey: ['public-provinces'], queryFn: getProvinces });
