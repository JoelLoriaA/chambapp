import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import { AvailableRequestList, getReplyErrorMessage, useAvailableServiceRequests } from '@/features/service-replies';

export const AvailableServiceRequestsPage = () => {
  const { data, isPending, isError, error } = useAvailableServiceRequests();

  return (
    <main className="page">
      <PageHeader
        title="Solicitudes disponibles"
        backTo="/service-provider"
        backLabel="Volver al inicio"
      />
      {isPending && <p className="muted">Consultando las solicitudes...</p>}
      {isError && <Alert tone="error">{getReplyErrorMessage(error)}</Alert>}
      {data && <AvailableRequestList requests={data} />}
    </main>
  );
};
