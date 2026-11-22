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
    return <p>Aún no hay prestadores que hayan respondido</p>;
  }

  return (
    <>
      <p>Rango de tarifa: {formatFeeRange(minFee, maxFee)}</p>
      <table className={styles.table}>
        <thead>
          <tr>
            <th>Prestador</th>
            <th>Tarifa propuesta</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {replies.map((reply) => (
            <tr key={reply.id}>
              <td>{reply.providerEmail}</td>
              <td>{formatColones(reply.proposedFee)}</td>
              <td>
                <button className={styles.button} type="button" onClick={() => onSelect(reply.id)}>
                  Seleccionar
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
};
