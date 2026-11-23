import type { ServiceRequestReply } from '@/features/service-hiring/types/service-hiring.types';
import { formatColones, formatFeeRange } from '@/utils/formatColones';
import styles from './ReplyList.module.css';

interface ReplyListProps {
  replies: ServiceRequestReply[];
  minFee: number;
  maxFee: number;
  onSelect: (replyId: string) => void;
}

export const ReplyList = ({ replies, minFee, maxFee, onSelect }: ReplyListProps) => {
  if (replies.length === 0) {
    return <p className="muted">Aún no hay prestadores que hayan respondido</p>;
  }

  return (
    <>
      <p className={styles.range}>
        <span className="material-symbols-rounded" aria-hidden="true">
          payments
        </span>
        <span>
          Rango de tarifa: <span className="amount">{formatFeeRange(minFee, maxFee)}</span>
        </span>
      </p>
      <ul className={styles.list}>
        {replies.map((reply) => (
          <li key={reply.id} className={styles.card}>
            <span className={styles.avatar} aria-hidden="true">
              {reply.providerEmail.charAt(0).toUpperCase()}
            </span>
            <div className={styles.info}>
              <span className={styles.label}>Prestador</span>
              <span className={styles.provider}>{reply.providerEmail}</span>
            </div>
            <div className={styles.fee}>
              <span className={styles.label}>Tarifa propuesta</span>
              <span className={styles.amount}>{formatColones(reply.proposedFee)}</span>
            </div>
            <button
              className={`btn btn-primary ${styles.select}`}
              type="button"
              onClick={() => onSelect(reply.id)}
            >
              Seleccionar
              <span className="material-symbols-rounded" aria-hidden="true">
                arrow_forward
              </span>
            </button>
          </li>
        ))}
      </ul>
    </>
  );
};
