import { useQuery } from '@tanstack/react-query';
import { getHealth } from '@/features/health/api/health.service';

export const useHealth = () =>
  useQuery({ queryKey: ['health'], queryFn: getHealth, retry: false });
