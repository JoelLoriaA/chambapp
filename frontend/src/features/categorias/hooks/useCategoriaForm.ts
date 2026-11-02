import { useState } from 'react';
import type { CrearCategoriaRequest } from '@/features/categorias/types/categorias.types';

export type CampoCategoria = keyof CrearCategoriaRequest;
export type ErroresCategoria = Partial<Record<CampoCategoria, string>>;

const MENSAJES = {
  nombre: 'Falta el nombre',
  tarifaMinima: 'Falta la tarifa mínima',
  tarifaMaxima: 'Falta la tarifa máxima',
  porcentajeComision: 'Falta el porcentaje de comisión',
  tarifaMinimaInvalida: 'La tarifa mínima debe ser mayor que ₡0',
  rangoInvalido: 'La tarifa máxima no puede ser menor que la tarifa mínima',
  comisionInvalida: 'El porcentaje de comisión debe estar entre 0 % y 100 %',
} as const;

export const validarCategoria = (datos: CrearCategoriaRequest): ErroresCategoria => {
  const errores: ErroresCategoria = {};
  if (!datos.nombre.trim()) {
    errores.nombre = MENSAJES.nombre;
  }
  if (datos.tarifaMinima === null) {
    errores.tarifaMinima = MENSAJES.tarifaMinima;
  } else if (datos.tarifaMinima <= 0) {
    errores.tarifaMinima = MENSAJES.tarifaMinimaInvalida;
  }
  if (datos.tarifaMaxima === null) {
    errores.tarifaMaxima = MENSAJES.tarifaMaxima;
  } else if (datos.tarifaMinima !== null && datos.tarifaMaxima < datos.tarifaMinima) {
    errores.tarifaMaxima = MENSAJES.rangoInvalido;
  }
  if (datos.porcentajeComision === null) {
    errores.porcentajeComision = MENSAJES.porcentajeComision;
  } else if (datos.porcentajeComision < 0 || datos.porcentajeComision > 100) {
    errores.porcentajeComision = MENSAJES.comisionInvalida;
  }
  return errores;
};

const VALORES_INICIALES: CrearCategoriaRequest = {
  nombre: '',
  tarifaMinima: null,
  tarifaMaxima: null,
  porcentajeComision: null,
};

export const useCategoriaForm = () => {
  const [valores, setValores] = useState<CrearCategoriaRequest>(VALORES_INICIALES);
  const [errores, setErrores] = useState<ErroresCategoria>({});

  const cambiarCampo = (campo: CampoCategoria, valor: string | number | null) => {
    setValores((actuales) => ({
      ...actuales,
      [campo]: valor,
    }));
    setErrores((actuales) => ({ ...actuales, [campo]: undefined }));
  };

  const validar = (): boolean => {
    const nuevosErrores = validarCategoria(valores);
    setErrores(nuevosErrores);
    return Object.keys(nuevosErrores).length === 0;
  };

  const limpiar = () => {
    setValores(VALORES_INICIALES);
    setErrores({});
  };

  return { valores, errores, cambiarCampo, validar, limpiar };
};
