import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { consultarCategorias, registrarCategoria } from '@/features/categorias/api/categorias.service';
import type { NuevaCategoriaServicio } from '@/features/categorias/types/categorias.types';

export const CATEGORIAS_QUERY_KEY = ['categorias-servicio'];

export const useCategorias = () =>
  useQuery({ queryKey: CATEGORIAS_QUERY_KEY, queryFn: consultarCategorias, retry: false });

export const useRegistrarCategoria = () => {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (categoria: NuevaCategoriaServicio) => registrarCategoria(categoria),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: CATEGORIAS_QUERY_KEY }),
  });
};
