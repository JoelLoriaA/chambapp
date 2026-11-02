export type CategoriaServicio = {
  id: string;
  nombre: string;
  tarifaMinima: number;
  tarifaMaxima: number;
  porcentajeComision: number;
  activa: boolean;
};

export type CategoriasServicioResponse = {
  categorias: CategoriaServicio[];
};

export type NuevaCategoriaServicio = {
  nombre: string;
  tarifaMinima: number;
  tarifaMaxima: number;
  porcentajeComision: number;
};
