import type { CategoriaResponse } from '@/features/categorias/types/categorias.types';
import styles from './ListaCategorias.module.css';

interface ListaCategoriasProps {
  categorias: CategoriaResponse[];
}

const formatoMoneda = new Intl.NumberFormat('es-CR', {
  style: 'currency',
  currency: 'CRC',
  maximumFractionDigits: 2,
});

export const ListaCategorias = ({ categorias }: ListaCategoriasProps) => (
  <table className={styles.tabla}>
    <thead>
      <tr>
        <th>Nombre</th>
        <th>Tarifa mínima</th>
        <th>Tarifa máxima</th>
        <th>Comisión</th>
        <th>Estado</th>
      </tr>
    </thead>
    <tbody>
      {categorias.map((categoria) => (
        <tr key={categoria.id}>
          <td>{categoria.nombre}</td>
          <td>{formatoMoneda.format(categoria.tarifaMinima)}</td>
          <td>{formatoMoneda.format(categoria.tarifaMaxima)}</td>
          <td>{categoria.porcentajeComision}%</td>
          <td>{categoria.activa ? 'Activa' : 'Inactiva'}</td>
        </tr>
      ))}
    </tbody>
  </table>
);
