import { Badge } from '@/components/Badge/Badge';
import type { ServiceCategoryResponse } from '@/features/service-categories/types/service-categories.types';
import { formatColonesWithDecimals } from '@/utils/formatColones';

interface ServiceCategoryListProps {
  categories: ServiceCategoryResponse[];
  onDeactivate: (category: ServiceCategoryResponse) => void;
  isDeactivating: boolean;
}

const percentageFormat = new Intl.NumberFormat('es-CR', { maximumFractionDigits: 2 });

const formatPercentage = (value: number): string => `${percentageFormat.format(value)} %`;

export const ServiceCategoryList = ({
  categories,
  onDeactivate,
  isDeactivating,
}: ServiceCategoryListProps) => {
  if (categories.length === 0) {
    return <p className="muted">No hay categorías de servicio registradas.</p>;
  }

  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            <th scope="col">Nombre</th>
            <th scope="col" className="number">
              Tarifa mínima
            </th>
            <th scope="col" className="number">
              Tarifa máxima
            </th>
            <th scope="col" className="number">
              Comisión
            </th>
            <th scope="col">Estado</th>
            <th scope="col">Acciones</th>
          </tr>
        </thead>
        <tbody>
          {categories.map((category) => (
            <tr key={category.id}>
              <td data-label="Nombre">
                <strong>{category.name}</strong>
              </td>
              <td data-label="Tarifa mínima" className="number">
                {formatColonesWithDecimals(category.minFee)}
              </td>
              <td data-label="Tarifa máxima" className="number">
                {formatColonesWithDecimals(category.maxFee)}
              </td>
              <td data-label="Comisión" className="number">
                {formatPercentage(category.commissionPercentage)}
              </td>
              <td data-label="Estado">
                <Badge tone={category.active ? 'success' : 'neutral'}>
                  {category.active ? 'Activa' : 'Inactiva'}
                </Badge>
              </td>
              <td className="cell-actions">
                {category.active && (
                  <button
                    className="btn btn-danger btn-small"
                    type="button"
                    disabled={isDeactivating}
                    onClick={() => onDeactivate(category)}
                  >
                    <span className="material-symbols-rounded" aria-hidden="true">
                      block
                    </span>
                    Desactivar
                  </button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};
