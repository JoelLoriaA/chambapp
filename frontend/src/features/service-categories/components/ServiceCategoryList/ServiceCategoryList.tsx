import type { ServiceCategoryResponse } from '@/features/service-categories/types/service-categories.types';
import styles from './ServiceCategoryList.module.css';

interface ServiceCategoryListProps {
  categories: ServiceCategoryResponse[];
  onDeactivate: (category: ServiceCategoryResponse) => void;
  isDeactivating: boolean;
}

const numberFormat = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 2 });

const formatColones = (amount: number): string => `₡${numberFormat.format(amount)}`;

const formatPercentage = (value: number): string => `${numberFormat.format(value)} %`;

export const ServiceCategoryList = ({
  categories,
  onDeactivate,
  isDeactivating,
}: ServiceCategoryListProps) => {
  if (categories.length === 0) {
    return <p>No hay categorías de servicio registradas.</p>;
  }

  return (
    <table className={styles.table}>
      <thead>
        <tr>
          <th scope="col">Nombre</th>
          <th scope="col">Tarifa mínima</th>
          <th scope="col">Tarifa máxima</th>
          <th scope="col">Comisión</th>
          <th scope="col">Estado</th>
          <th scope="col">Acciones</th>
        </tr>
      </thead>
      <tbody>
        {categories.map((category) => (
          <tr key={category.id}>
            <td>{category.name}</td>
            <td className={styles.number}>{formatColones(category.minFee)}</td>
            <td className={styles.number}>{formatColones(category.maxFee)}</td>
            <td className={styles.number}>{formatPercentage(category.commissionPercentage)}</td>
            <td>{category.active ? 'Activa' : 'Inactiva'}</td>
            <td>
              {category.active && (
                <button
                  className={styles.button}
                  type="button"
                  disabled={isDeactivating}
                  onClick={() => onDeactivate(category)}
                >
                  Desactivar
                </button>
              )}
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};
