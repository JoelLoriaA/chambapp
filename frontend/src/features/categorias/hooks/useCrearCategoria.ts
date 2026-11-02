import { useMutation, useQueryClient } from '@tanstack/react-query';
import { crearCategoria } from '@/features/categorias/api/categorias.service';

export const useCrearCategoria = () => {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: crearCategoria,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['categorias', 'admin'] }),
  });
};
