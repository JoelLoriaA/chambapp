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
  <section>
    <h2>Resumen de la contratación</h2>
    <dl className={styles.summary}>
      <dt>Prestador</dt>
      <dd>{reply.providerEmail}</dd>
      <dt>Categoría</dt>
      <dd>{categoryName}</dd>
      <dt>Tarifa propuesta</dt>
      <dd>{formatColones(reply.proposedFee)}</dd>
      <dt>Método de pago</dt>
      <dd>Efectivo</dd>
    </dl>
    <div className={styles.actions}>
      <button className={styles.primary} type="button" disabled={isSubmitting} onClick={onConfirm}>
        Confirmar contratación
      </button>
      <button className={styles.secondary} type="button" onClick={onBack}>
        Volver a la lista
      </button>
    </div>
  </section>
);
