import { doGet, doPost } from '@/services/http.service';
import type { CategoriaResponse, CrearCategoriaRequest } from '@/features/categorias/types/categorias.types';

const CATEGORIAS_URL = '/api/private/admin/categorias';

export const consultarCategorias = (): Promise<CategoriaResponse[]> =>
  doGet<CategoriaResponse[]>(CATEGORIAS_URL);

export const crearCategoria = (datos: CrearCategoriaRequest): Promise<CategoriaResponse> =>
  doPost<CategoriaResponse, CrearCategoriaRequest>(CATEGORIAS_URL, datos);
