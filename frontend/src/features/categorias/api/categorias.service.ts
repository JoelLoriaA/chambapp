import { doGet, doPost } from '@/services/http.service';
import type {
  CategoriaServicio,
  CategoriasServicioResponse,
  NuevaCategoriaServicio,
} from '@/features/categorias/types/categorias.types';

export const consultarCategorias = async (): Promise<CategoriaServicio[]> => {
  const response = await doGet<CategoriasServicioResponse>('/api/public/categorias-servicio');
  return response.categorias;
};

export const registrarCategoria = (categoria: NuevaCategoriaServicio): Promise<CategoriaServicio> =>
  doPost<CategoriaServicio, NuevaCategoriaServicio>('/api/private/admin/categorias-servicio', categoria);
