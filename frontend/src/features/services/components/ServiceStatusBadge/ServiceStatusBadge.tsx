import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';
import styles from './ServiceStatusBadge.module.css';

const STATUS_CLASS_NAMES: Record<ServiceStatus, string> = {
  CONFIRMED: styles.confirmed,
  ON_THE_WAY: styles.onTheWay,
  IN_PROGRESS: styles.inProgress,
  COMPLETED: styles.completed,
  CANCELLED: styles.cancelled,
};

interface ServiceStatusBadgeProps {
  status: ServiceStatus;
}

export const ServiceStatusBadge = ({ status }: ServiceStatusBadgeProps) => (
  <span className={`${styles.badge} ${STATUS_CLASS_NAMES[status]}`}>
    {SERVICE_STATUS_LABELS[status]}
  </span>
);
