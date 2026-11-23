import { useState } from 'react';
import type { ChangeEvent, FormEvent } from 'react';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';
import { RequestLocationMap } from '@/features/service-replies/components/RequestLocationMap/RequestLocationMap';
import type {
  AvailableServiceRequest,
  ProviderReply,
} from '@/features/service-replies/types/service-replies.types';
import { formatColones, formatFeeRange } from '@/utils/formatColones';
import styles from './ReplyForm.module.css';

interface ReplyFormProps {
  request: AvailableServiceRequest;
  reply: ProviderReply | null;
  isSubmitting: boolean;
  error: string | null;
  onSubmit: (fee: number | null) => void;
  onDismiss: () => void;
}

const NON_DIGITS = /\D/g;

export const ReplyForm = ({
  request,
  reply,
  isSubmitting,
  error,
  onSubmit,
  onDismiss,
}: ReplyFormProps) => {
  const [fee, setFee] = useState('');

  const handleChange = (event: ChangeEvent<HTMLInputElement>) => {
    setFee(event.target.value.replace(NON_DIGITS, ''));
  };

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit(fee === '' ? null : Number(fee));
  };

  return (
    <section className="stack">
      <Card>
        <dl className="data-list">
          <dt>Número</dt>
          <dd>{request.requestNumber}</dd>
          <dt>Categoría</dt>
          <dd>{request.categoryName}</dd>
          <dt>Zona</dt>
          <dd>
            {request.provinceName}, {request.cantonName}
          </dd>
          <dt>Descripción</dt>
          <dd>{request.description}</dd>
        </dl>
        <p className={styles.range}>
          <span className="material-symbols-rounded" aria-hidden="true">
            payments
          </span>
          <span>
            Rango de tarifa:{' '}
            <span className="amount">{formatFeeRange(request.minFee, request.maxFee)}</span>
          </span>
        </p>
        <RequestLocationMap provinceName={request.provinceName} cantonName={request.cantonName} />
      </Card>
      {reply ? (
        <Alert tone="success">Ya respondió con {formatColones(reply.proposedFee)}</Alert>
      ) : (
        <Card>
          <form className="form" onSubmit={handleSubmit} noValidate>
            <label className="field">
              Tarifa propuesta (₡)
              <span className={styles.money}>
                <span className={styles.prefix} aria-hidden="true">
                  ₡
                </span>
                <input
                  className={`input ${styles.feeInput}`}
                  type="text"
                  inputMode="numeric"
                  autoComplete="off"
                  value={fee}
                  onChange={handleChange}
                />
              </span>
            </label>
            {error && <Alert tone="error">{error}</Alert>}
            <div className="actions">
              <button className="btn btn-primary" type="submit" disabled={isSubmitting}>
                <span className="material-symbols-rounded" aria-hidden="true">
                  send
                </span>
                Enviar respuesta
              </button>
              <button
                className="btn btn-secondary"
                type="button"
                disabled={isSubmitting}
                onClick={onDismiss}
              >
                <span className="material-symbols-rounded" aria-hidden="true">
                  close
                </span>
                Descartar solicitud
              </button>
            </div>
          </form>
        </Card>
      )}
    </section>
  );
};
