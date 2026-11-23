import { Card } from '@/components/Card/Card';
import type { ServiceRequestReply } from '@/features/service-hiring/types/service-hiring.types';
import { formatColones } from '@/utils/formatColones';
import styles from './HireSummary.module.css';

interface HireSummaryProps {
  reply: ServiceRequestReply;
  categoryName: string;
  isSubmitting: boolean;
  onConfirm: () => void;
  onBack: () => void;
}

export const HireSummary = ({
  reply,
  categoryName,
  isSubmitting,
  onConfirm,
  onBack,
}: HireSummaryProps) => (
  <Card title="Resumen de la contratación" icon="handshake" highlighted>
    <dl className="data-list">
      <dt>Prestador</dt>
      <dd>{reply.providerEmail}</dd>
      <dt>Categoría</dt>
      <dd>{categoryName}</dd>
      <dt>Método de pago</dt>
      <dd>Efectivo</dd>
    </dl>
    <div className={styles.fee}>
      <span className="eyebrow">Tarifa propuesta</span>
      <span className={styles.amount}>{formatColones(reply.proposedFee)}</span>
    </div>
    <div className="actions">
      <button className="btn btn-primary" type="button" disabled={isSubmitting} onClick={onConfirm}>
        <span className="material-symbols-rounded" aria-hidden="true">
          check_circle
        </span>
        Confirmar contratación
      </button>
      <button className="btn btn-secondary" type="button" onClick={onBack}>
        <span className="material-symbols-rounded" aria-hidden="true">
          arrow_back
        </span>
        Volver a la lista
      </button>
    </div>
  </Card>
);
