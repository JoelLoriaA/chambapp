import { useQuery } from '@tanstack/react-query';
import { getProvinces } from '@/features/service-requests/api/service-requests.service';

export const useProvinces = () => useQuery({ queryKey: ['provinces'], queryFn: getProvinces });
