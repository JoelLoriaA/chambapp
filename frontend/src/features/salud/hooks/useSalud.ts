import { useQuery } from '@tanstack/react-query';
import { consultarSalud } from '@/features/salud/api/salud.service';

export const useSalud = () =>
  useQuery({ queryKey: ['salud'], queryFn: consultarSalud, retry: false });
