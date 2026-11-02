import { useQuery } from '@tanstack/react-query';
import { consultarCategorias } from '@/features/categorias/api/categorias.service';

export const useCategorias = () =>
  useQuery({
    queryKey: ['categorias', 'admin'],
    queryFn: consultarCategorias,
    retry: false,
  });
