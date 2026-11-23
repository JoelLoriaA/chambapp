import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import { useClientServiceRequests } from '@/features/service-requests';
import {
  HireSummary,
  ReplyList,
  useHireProvider,
  useServiceRequestReplies,
} from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';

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
    <main className="page">
      <PageHeader
        title="Respuestas de los prestadores"
        backTo="/client/service-requests"
        backLabel="Volver a mis solicitudes"
      />
      {isPending && <p className="muted">Consultando las respuestas...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {hireProvider.isError && <Alert tone="error">{getErrorMessage(hireProvider.error)}</Alert>}
      {data && data.requestStatus !== 'PENDING' && (
        <Alert tone="info">Esta solicitud ya no admite contratar prestadores.</Alert>
      )}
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
