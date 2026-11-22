import { ServiceStatusBadge } from '@/features/services/components/ServiceStatusBadge/ServiceStatusBadge';
import type { ServiceTracking } from '@/features/services/types/services.types';
import { formatColones } from '@/utils/formatColones';
import styles from './ServiceSummary.module.css';

interface ServiceSummaryProps {
  service: ServiceTracking;
}

export const ServiceSummary = ({ service }: ServiceSummaryProps) => (
  <dl className={styles.summary}>
    <dt>Solicitud</dt>
    <dd>{service.requestNumber}</dd>
    <dt>Categoría</dt>
    <dd>{service.categoryName}</dd>
    <dt>Ubicación</dt>
    <dd>
      {service.cantonName}, {service.provinceName}
    </dd>
    <dt>Tarifa final</dt>
    <dd>{formatColones(service.finalFee)}</dd>
    <dt>Estado</dt>
    <dd>
      <ServiceStatusBadge status={service.status} />
    </dd>
    <dt>Última actualización</dt>
    <dd>{new Date(service.updatedAt).toLocaleString('es-CR')}</dd>
  </dl>
);
