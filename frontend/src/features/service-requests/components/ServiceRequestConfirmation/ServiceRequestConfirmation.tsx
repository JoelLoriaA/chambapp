import { Badge } from '@/components/Badge/Badge';
import { Card } from '@/components/Card/Card';
import {
  REQUEST_STATUS_LABELS,
  REQUEST_STATUS_TONES,
} from '@/features/service-requests/serviceRequestStatusLabels';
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
    <div className={styles.hero}>
      <span className={`material-symbols-rounded ${styles.check}`} aria-hidden="true">
        check
      </span>
      <h1>Solicitud publicada</h1>
    </div>
    <Card>
      <dl className="data-list">
        <dt>Número</dt>
        <dd>{request.requestNumber}</dd>
        <dt>Estado</dt>
        <dd>
          <Badge tone={REQUEST_STATUS_TONES[request.status]}>
            {REQUEST_STATUS_LABELS[request.status]}
          </Badge>
        </dd>
        <dt>Tarifa estimada</dt>
        <dd className="amount">{formatFeeRange(request.minFee, request.maxFee)}</dd>
        <dt>Ubicación</dt>
        <dd>
          {request.cantonName}, {request.provinceName}. {request.addressDetail}
        </dd>
      </dl>
    </Card>
    <button className="btn btn-primary btn-block" type="button" onClick={onViewRequests}>
      <span className="material-symbols-rounded" aria-hidden="true">
        visibility
      </span>
      Ver mis solicitudes
    </button>
  </section>
);
