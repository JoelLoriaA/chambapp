import { Link } from 'react-router-dom';
import type { AvailableServiceRequest } from '@/features/service-replies/types/service-replies.types';
import { formatFeeRange } from '@/utils/formatColones';
import styles from './AvailableRequestList.module.css';

interface AvailableRequestListProps {
  requests: AvailableServiceRequest[];
}

export const AvailableRequestList = ({ requests }: AvailableRequestListProps) => {
  if (requests.length === 0) {
    return <p>No hay solicitudes disponibles por el momento</p>;
  }

  return (
    <table className={styles.table}>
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
            <td>{request.requestNumber}</td>
            <td>{request.categoryName}</td>
            <td>
              {request.provinceName}, {request.cantonName}
            </td>
            <td>{request.description}</td>
            <td>{formatFeeRange(request.minFee, request.maxFee)}</td>
            <td>
              <Link to={`/service-provider/available-requests/${request.id}`}>Ver detalle</Link>
            </td>
          </tr>
        ))}
      </tbody>
    </table>
  );
};
