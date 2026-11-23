import { Link } from 'react-router-dom';
import type { AvailableServiceRequest } from '@/features/service-replies/types/service-replies.types';
import { formatFeeRange } from '@/utils/formatColones';

interface AvailableRequestListProps {
  requests: AvailableServiceRequest[];
}

export const AvailableRequestList = ({ requests }: AvailableRequestListProps) => {
  if (requests.length === 0) {
    return <p className="muted">No hay solicitudes disponibles por el momento</p>;
  }

  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            <th>Número</th>
            <th>Categoría</th>
            <th>Zona</th>
            <th>Descripción</th>
            <th>Rango de tarifa</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {requests.map((request) => (
            <tr key={request.id}>
              <td data-label="Número">
                <strong>{request.requestNumber}</strong>
              </td>
              <td data-label="Categoría">{request.categoryName}</td>
              <td data-label="Zona">
                {request.provinceName}, {request.cantonName}
              </td>
              <td data-label="Descripción" className="cell-wrap">
                {request.description}
              </td>
              <td data-label="Rango de tarifa" className="amount">
                {formatFeeRange(request.minFee, request.maxFee)}
              </td>
              <td className="cell-actions">
                <Link
                  className="btn btn-primary btn-small"
                  to={`/service-provider/available-requests/${request.id}`}
                >
                  Ver detalle
                </Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};
