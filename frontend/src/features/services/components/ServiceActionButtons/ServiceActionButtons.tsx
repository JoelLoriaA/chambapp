import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';
import styles from './ServiceActionButtons.module.css';

interface ServiceActionButtonsProps {
  allowedNextStatus: ServiceStatus | null;
  canCancel: boolean;
  isSubmitting: boolean;
  errorMessage: string | null;
  onCancel: () => void;
  // Only the provider advances the status (FR-005); the client view leaves it out.
  onAdvance?: (targetStatus: ServiceStatus) => void;
}

export const ServiceActionButtons = ({
  allowedNextStatus,
  canCancel,
  isSubmitting,
  errorMessage,
  onCancel,
  onAdvance,
}: ServiceActionButtonsProps) => (
  <section>
    {errorMessage && (
      <p className={styles.error} role="alert">
        {errorMessage}
      </p>
    )}
    <div className={styles.actions}>
      {onAdvance && allowedNextStatus && (
        <button
          className={styles.primary}
          type="button"
          disabled={isSubmitting}
          onClick={() => onAdvance(allowedNextStatus)}
        >
          Registrar «{SERVICE_STATUS_LABELS[allowedNextStatus]}»
        </button>
      )}
      {canCancel && (
        <button className={styles.secondary} type="button" onClick={onCancel}>
          Cancelar servicio
        </button>
      )}
    </div>
  </section>
);
