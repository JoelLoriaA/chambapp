import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import {
  ReplyForm,
  getReplyErrorMessage,
  useAvailableServiceRequest,
  useDismissRequest,
  useReplyToRequest,
} from '@/features/service-replies';

export const AvailableServiceRequestPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const [replySent, setReplySent] = useState(false);
  const { data, isPending, isError, error } = useAvailableServiceRequest(id);
  const replyToRequest = useReplyToRequest(id);
  const dismissRequest = useDismissRequest(id);

  const handleSubmit = (fee: number | null) => {
    replyToRequest.mutate({ proposedFee: fee }, { onSuccess: () => setReplySent(true) });
  };

  const handleDismiss = () => {
    dismissRequest.mutate(undefined, {
      onSuccess: () => navigate('/service-provider/available-requests'),
    });
  };

  const actionError = replyToRequest.isError
    ? getReplyErrorMessage(replyToRequest.error)
    : dismissRequest.isError
      ? getReplyErrorMessage(dismissRequest.error)
      : null;

  return (
    <main className="page">
      <PageHeader
        title="Solicitud disponible"
        backTo="/service-provider/available-requests"
        backLabel="Volver a las solicitudes disponibles"
      />
      {isPending && <p className="muted">Consultando la solicitud...</p>}
      {isError && <Alert tone="error">{getReplyErrorMessage(error)}</Alert>}
      {replySent && <Alert tone="success">Su respuesta fue enviada</Alert>}
      {data && (
        <ReplyForm
          request={data.request}
          reply={data.reply}
          isSubmitting={replyToRequest.isPending || dismissRequest.isPending}
          error={actionError}
          onSubmit={handleSubmit}
          onDismiss={handleDismiss}
        />
      )}
    </main>
  );
};
