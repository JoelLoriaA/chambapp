import { REQUEST_STATUS_LABELS } from '@/features/service-requests/serviceRequestStatusLabels';
import type { ServiceRequestResponse } from '@/features/service-requests/types/service-requests.types';
import { formatFeeRange } from '@/utils/formatColones';
import styles from './ServiceRequestConfirmation.module.css';

interface ServiceRequestConfirmationProps {
  request: ServiceRequestResponse;
  onViewRequests: () => void;
}

export const ServiceRequestConfirmation = ({
  request,
  onViewRequests,
}: ServiceRequestConfirmationProps) => (
  <section className={styles.confirmation}>
    <h2>Solicitud publicada</h2>
    <dl className={styles.details}>
      <dt>Número</dt>
      <dd>{request.requestNumber}</dd>
      <dt>Estado</dt>
      <dd>{REQUEST_STATUS_LABELS[request.status]}</dd>
      <dt>Tarifa estimada</dt>
      <dd>{formatFeeRange(request.minFee, request.maxFee)}</dd>
      <dt>Ubicación</dt>
      <dd>
        {request.cantonName}, {request.provinceName}. {request.addressDetail}
      </dd>
    </dl>
    <button className={styles.button} type="button" onClick={onViewRequests}>
      Ver mis solicitudes
    </button>
  </section>
);
