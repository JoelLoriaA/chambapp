import type { FormEvent } from 'react';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';

const REJECTION_REASON_MAX_LENGTH = 500;

interface RejectionFormProps {
  reason: string;
  // Server message (FA-02 or the 500-character limit).
  error: string | null;
  isSubmitting: boolean;
  onChange: (reason: string) => void;
  onCancel: () => void;
  onSubmit: () => void;
}

// The reason is not validated here: the backend answers FA-02 and the length limit.
export const RejectionForm = ({
  reason,
  error,
  isSubmitting,
  onChange,
  onCancel,
  onSubmit,
}: RejectionFormProps) => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <Card title="Rechazar perfil" icon="block">
      <form className="form" onSubmit={handleSubmit} noValidate>
        <label className="field">
          Motivo del rechazo
          <textarea
            className="input"
            rows={4}
            maxLength={REJECTION_REASON_MAX_LENGTH}
            value={reason}
            aria-invalid={error !== null}
            aria-describedby="rejection-reason-count"
            onChange={(event) => onChange(event.target.value)}
          />
          <span id="rejection-reason-count" className="muted">
            {reason.length}/{REJECTION_REASON_MAX_LENGTH}
          </span>
        </label>
        {error && <Alert tone="error">{error}</Alert>}
        <div className="actions">
          <button className="btn btn-danger" type="submit" disabled={isSubmitting}>
            <span className="material-symbols-rounded" aria-hidden="true">
              block
            </span>
            Rechazar perfil
          </button>
          <button
            className="btn btn-secondary"
            type="button"
            disabled={isSubmitting}
            onClick={onCancel}
          >
            <span className="material-symbols-rounded" aria-hidden="true">
              close
            </span>
            Cancelar
          </button>
        </div>
      </form>
    </Card>
  );
};
