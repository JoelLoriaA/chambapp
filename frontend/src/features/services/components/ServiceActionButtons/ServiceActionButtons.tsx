import { Alert } from '@/components/Alert/Alert';
import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';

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
  <section className="stack">
    {errorMessage && <Alert tone="error">{errorMessage}</Alert>}
    <div className="actions">
      {onAdvance && allowedNextStatus && (
        <button
          className="btn btn-primary"
          type="button"
          disabled={isSubmitting}
          onClick={() => onAdvance(allowedNextStatus)}
        >
          <span className="material-symbols-rounded" aria-hidden="true">
            play_circle
          </span>
          Registrar «{SERVICE_STATUS_LABELS[allowedNextStatus]}»
        </button>
      )}
      {canCancel && (
        <button className="btn btn-danger" type="button" onClick={onCancel}>
          Cancelar servicio
        </button>
      )}
    </div>
  </section>
);
