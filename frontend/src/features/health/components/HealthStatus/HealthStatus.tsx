import type { HealthResponse } from '@/features/health/types/health.types';
import styles from './HealthStatus.module.css';

interface HealthStatusProps {
  health: HealthResponse;
}

export const HealthStatus = ({ health }: HealthStatusProps) => (
  <dl className={styles.status}>
    <dt>Estado del backend</dt>
    <dd>{health.status}</dd>
    <dt>Categorías activas</dt>
    <dd>{health.activeCategories}</dd>
    <dt>Fecha de la respuesta</dt>
    <dd>{new Date(health.timestamp).toLocaleString('es-CR')}</dd>
  </dl>
);
