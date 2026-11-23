import { Link } from 'react-router-dom';
import { Badge } from '@/components/Badge/Badge';
import {
  REQUEST_STATUS_LABELS,
  REQUEST_STATUS_TONES,
} from '@/features/service-requests/serviceRequestStatusLabels';
import type { ServiceRequestResponse } from '@/features/service-requests/types/service-requests.types';
import { formatFeeRange } from '@/utils/formatColones';
import { formatDate } from '@/utils/formatDate';

interface ServiceRequestListProps {
  requests: ServiceRequestResponse[];
  onCancel: (id: string) => void;
  isCancelling: boolean;
}

export const ServiceRequestList = ({ requests, onCancel, isCancelling }: ServiceRequestListProps) => (
  <div className="table-wrap">
    <table className="table">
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
            <td data-label="Número">
              <strong>{request.requestNumber}</strong>
            </td>
            <td data-label="Categoría">{request.categoryName}</td>
            <td data-label="Ubicación">
              {request.cantonName}, {request.provinceName}
            </td>
            <td data-label="Estado">
              <Badge tone={REQUEST_STATUS_TONES[request.status]}>
                {REQUEST_STATUS_LABELS[request.status]}
              </Badge>
            </td>
            <td data-label="Fecha">{formatDate(request.createdAt)}</td>
            <td data-label="Tarifa estimada" className="amount">
              {formatFeeRange(request.minFee, request.maxFee)}
            </td>
            <td className="cell-actions">
              {request.status === 'PENDING' && (
                <>
                  <Link
                    className="btn btn-primary btn-small"
                    to={`/client/service-requests/${request.id}/replies`}
                  >
                    Ver respuestas
                  </Link>
                  <button
                    className="btn btn-danger btn-small"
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
  </div>
);
