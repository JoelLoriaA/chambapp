export interface CategoriaResponse {
  id: string;
  nombre: string;
  tarifaMinima: number;
  tarifaMaxima: number;
  porcentajeComision: number;
  activa: boolean;
}

export interface CrearCategoriaRequest {
  nombre: string;
  tarifaMinima: number | null;
  tarifaMaxima: number | null;
  porcentajeComision: number | null;
}
