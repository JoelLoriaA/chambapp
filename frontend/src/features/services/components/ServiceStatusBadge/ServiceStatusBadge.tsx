import { Badge } from '@/components/Badge/Badge';
import {
  SERVICE_STATUS_LABELS,
  SERVICE_STATUS_TONES,
  type ServiceStatus,
} from '@/utils/serviceStatus';

interface ServiceStatusBadgeProps {
  status: ServiceStatus;
}

export const ServiceStatusBadge = ({ status }: ServiceStatusBadgeProps) => (
  <Badge tone={SERVICE_STATUS_TONES[status]}>{SERVICE_STATUS_LABELS[status]}</Badge>
);
