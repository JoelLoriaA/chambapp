import { Link } from 'react-router-dom';
import { REQUEST_STATUS_LABELS } from '@/features/service-requests/serviceRequestStatusLabels';
import type { ServiceRequestResponse } from '@/features/service-requests/types/service-requests.types';
import { formatFeeRange } from '@/utils/formatColones';
import styles from './ServiceRequestList.module.css';

interface ServiceRequestListProps {
  requests: ServiceRequestResponse[];
  onCancel: (id: string) => void;
  isCancelling: boolean;
}

export const ServiceRequestList = ({ requests, onCancel, isCancelling }: ServiceRequestListProps) => (
  <table className={styles.table}>
    <thead>
      <tr>
        <th>Número</th>
        <th>Categoría</th>
        <th>Ubicación</th>
        <th>Estado</th>
        <th>Fecha</th>
        <th>Tarifa estimada</th>
        <th>Acciones</th>
      </tr>
    </thead>
    <tbody>
      {requests.map((request) => (
        <tr key={request.id}>
          <td>{request.requestNumber}</td>
          <td>{request.categoryName}</td>
          <td>
            {request.cantonName}, {request.provinceName}
          </td>
          <td>{REQUEST_STATUS_LABELS[request.status]}</td>
          <td>{new Date(request.createdAt).toLocaleString('es-CR')}</td>
          <td>{formatFeeRange(request.minFee, request.maxFee)}</td>
          <td>
            {request.status === 'PENDING' && (
              <>
                <Link to={`/client/service-requests/${request.id}/replies`}>Ver respuestas</Link>{' '}
                <button
                  className={styles.button}
                  type="button"
                  disabled={isCancelling}
                  onClick={() => onCancel(request.id)}
                >
                  Cancelar solicitud
                </button>
              </>
            )}
          </td>
        </tr>
      ))}
    </tbody>
  </table>
);
