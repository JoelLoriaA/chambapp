import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ReplyForm,
  getReplyErrorMessage,
  useAvailableServiceRequest,
  useDismissRequest,
  useReplyToRequest,
} from '@/features/service-replies';
import styles from './AvailableServiceRequestPage.module.css';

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
    <main>
      <h1>Solicitud disponible</h1>
      <Link to="/service-provider/available-requests">Volver a las solicitudes disponibles</Link>
      {isPending && <p>Consultando la solicitud...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getReplyErrorMessage(error)}
        </p>
      )}
      {replySent && <p role="status">Su respuesta fue enviada</p>}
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
