import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useClientServiceRequests } from '@/features/service-requests';
import {
  HireSummary,
  ReplyList,
  useHireProvider,
  useServiceRequestReplies,
} from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';
import styles from './ServiceRequestRepliesPage.module.css';

export const ServiceRequestRepliesPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [selectedReplyId, setSelectedReplyId] = useState<string | null>(null);
  const { data, isPending, isError, error, refetch } = useServiceRequestReplies(id);
  const requests = useClientServiceRequests();
  const hireProvider = useHireProvider(id);

  const selectedReply = data?.replies.find((reply) => reply.id === selectedReplyId);
  const categoryName = requests.data?.find((request) => request.id === id)?.categoryName ?? '';

  const handleSelect = (replyId: string) => {
    hireProvider.reset();
    setSelectedReplyId(replyId);
  };

  const handleConfirm = () => {
    if (!selectedReply) {
      return;
    }
    hireProvider.mutate(
      { replyId: selectedReply.id },
      {
        onSuccess: () => navigate('/client/services'),
        onError: () => {
          setSelectedReplyId(null);
          void refetch();
        },
      },
    );
  };

  return (
    <main>
      <h1>Respuestas de los prestadores</h1>
      <Link to="/client/service-requests">Volver a mis solicitudes</Link>
      {isPending && <p>Consultando las respuestas...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(error)}
        </p>
      )}
      {hireProvider.isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(hireProvider.error)}
        </p>
      )}
      {data && data.requestStatus !== 'PENDING' && <p>Esta solicitud ya no admite contratar prestadores.</p>}
      {data && data.requestStatus === 'PENDING' && selectedReply && (
        <HireSummary
          reply={selectedReply}
          categoryName={categoryName}
          isSubmitting={hireProvider.isPending}
          onConfirm={handleConfirm}
          onBack={() => setSelectedReplyId(null)}
        />
      )}
      {data && data.requestStatus === 'PENDING' && !selectedReply && (
        <ReplyList
          replies={data.replies}
          minFee={data.minFee}
          maxFee={data.maxFee}
          onSelect={handleSelect}
        />
      )}
    </main>
  );
};
