import { Card } from '@/components/Card/Card';
import { ServiceStatusBadge } from '@/features/services/components/ServiceStatusBadge/ServiceStatusBadge';
import type { ServiceTracking } from '@/features/services/types/services.types';
import { formatColones } from '@/utils/formatColones';
import styles from './ServiceSummary.module.css';

interface ServiceSummaryProps {
  service: ServiceTracking;
}

// As in the CU-05 prototype: request number and status on top, then the agreed fee.
export const ServiceSummary = ({ service }: ServiceSummaryProps) => (
  <Card>
    <div className={styles.top}>
      <div className={styles.request}>
        <span className="eyebrow">Solicitud</span>
        <span className={styles.number}>{service.requestNumber}</span>
      </div>
      <span>
        <span className="sr-only">Estado: </span>
        <ServiceStatusBadge status={service.status} />
      </span>
    </div>
    <dl className="data-list">
      <dt>Categoría</dt>
      <dd>{service.categoryName}</dd>
      <dt>Ubicación</dt>
      <dd>
        {service.cantonName}, {service.provinceName}
      </dd>
      <dt>Última actualización</dt>
      <dd>{new Date(service.updatedAt).toLocaleString('es-CR')}</dd>
    </dl>
    <div className={styles.fee}>
      <span className="eyebrow">Tarifa final</span>
      <span className={styles.amount}>{formatColones(service.finalFee)}</span>
    </div>
  </Card>
);
