import {
  CategoriaForm,
  ListaCategorias,
  useCategoriaForm,
  useCategorias,
  useCrearCategoria,
} from '@/features/categorias';
import { obtenerMensajeDeError } from '@/services/apiError';

export const CategoriasPage = () => {
  const categorias = useCategorias();
  const crearCategoria = useCrearCategoria();
  const formulario = useCategoriaForm();

  const confirmar = () => {
    if (formulario.validar()) {
      crearCategoria.mutate(formulario.valores, {
        onSuccess: formulario.limpiar,
      });
    }
  };

  return (
    <main>
      <h1>Categorías de servicio</h1>
      {categorias.isPending && <p>Consultando las categorías...</p>}
      {categorias.isError && <p role="alert">{obtenerMensajeDeError(categorias.error)}</p>}
      {categorias.data && <ListaCategorias categorias={categorias.data} />}
      {crearCategoria.isError && (
        <p role="alert">{obtenerMensajeDeError(crearCategoria.error)}</p>
      )}
      <CategoriaForm
        valores={formulario.valores}
        errores={formulario.errores}
        enviando={crearCategoria.isPending}
        onCambio={formulario.cambiarCampo}
        onConfirmar={confirmar}
      />
    </main>
  );
};
