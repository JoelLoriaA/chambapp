import type { CampoCategoria, ErroresCategoria } from '@/features/categorias/hooks/useCategoriaForm';
import type { CrearCategoriaRequest } from '@/features/categorias/types/categorias.types';
import styles from './CategoriaForm.module.css';

interface CategoriaFormProps {
  valores: CrearCategoriaRequest;
  errores: ErroresCategoria;
  enviando: boolean;
  onCambio: (campo: CampoCategoria, valor: string | number | null) => void;
  onConfirmar: () => void;
}

export const CategoriaForm = ({
  valores,
  errores,
  enviando,
  onCambio,
  onConfirmar,
}: CategoriaFormProps) => {
  const cambiarNumero = (campo: CampoCategoria, valor: string) => {
    onCambio(campo, valor === '' ? null : Number(valor));
  };

  return (
    <form
      className={styles.formulario}
      onSubmit={(event) => {
        event.preventDefault();
        onConfirmar();
      }}
    >
      <label>
        Nombre
        <input
          value={valores.nombre}
          onChange={(event) => onCambio('nombre', event.target.value)}
        />
        {errores.nombre && <span className={styles.error}>{errores.nombre}</span>}
      </label>
      <label>
        Tarifa mínima (₡)
        <input
          type="number"
          value={valores.tarifaMinima ?? ''}
          onChange={(event) => cambiarNumero('tarifaMinima', event.target.value)}
        />
        {errores.tarifaMinima && <span className={styles.error}>{errores.tarifaMinima}</span>}
      </label>
      <label>
        Tarifa máxima (₡)
        <input
          type="number"
          value={valores.tarifaMaxima ?? ''}
          onChange={(event) => cambiarNumero('tarifaMaxima', event.target.value)}
        />
        {errores.tarifaMaxima && <span className={styles.error}>{errores.tarifaMaxima}</span>}
      </label>
      <label>
        Comisión (%)
        <input
          type="number"
          value={valores.porcentajeComision ?? ''}
          onChange={(event) => cambiarNumero('porcentajeComision', event.target.value)}
        />
        {errores.porcentajeComision && (
          <span className={styles.error}>{errores.porcentajeComision}</span>
        )}
      </label>
      <button type="submit" disabled={enviando}>
        Crear categoría
      </button>
    </form>
  );
};
