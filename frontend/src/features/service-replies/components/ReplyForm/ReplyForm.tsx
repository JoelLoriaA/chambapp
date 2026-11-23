import { useState } from 'react';
import type { ChangeEvent, FormEvent } from 'react';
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
    <section>
      <dl className={styles.summary}>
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
        <dt>Rango de tarifa</dt>
        <dd>{formatFeeRange(request.minFee, request.maxFee)}</dd>
      </dl>
      {reply ? (
        <p>Ya respondió con {formatColones(reply.proposedFee)}</p>
      ) : (
        <form onSubmit={handleSubmit} noValidate>
          <label className={styles.field}>
            Tarifa propuesta (₡)
            <input
              className={styles.input}
              type="text"
              inputMode="numeric"
              autoComplete="off"
              value={fee}
              onChange={handleChange}
            />
          </label>
          {error && (
            <p className={styles.error} role="alert">
              {error}
            </p>
          )}
          <div className={styles.actions}>
            <button className={styles.primary} type="submit" disabled={isSubmitting}>
              Enviar respuesta
            </button>
            <button
              className={styles.secondary}
              type="button"
              disabled={isSubmitting}
              onClick={onDismiss}
            >
              Descartar solicitud
            </button>
          </div>
        </form>
      )}
    </section>
  );
};
