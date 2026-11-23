import type { HealthResponse } from '@/features/health/types/health.types';

interface HealthStatusProps {
  health: HealthResponse;
}

export const HealthStatus = ({ health }: HealthStatusProps) => (
  <dl className="data-list">
    <dt>Estado del backend</dt>
    <dd>{health.status}</dd>
    <dt>Categorías activas</dt>
    <dd>{health.activeCategories}</dd>
    <dt>Fecha de la respuesta</dt>
    <dd>{new Date(health.timestamp).toLocaleString('es-CR')}</dd>
  </dl>
);
