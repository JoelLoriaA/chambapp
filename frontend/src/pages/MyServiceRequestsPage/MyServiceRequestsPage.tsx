import { Link } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import {
  ServiceRequestList,
  useCancelServiceRequest,
  useClientServiceRequests,
} from '@/features/service-requests';
import { getErrorMessage } from '@/services/apiError';

export const MyServiceRequestsPage = () => {
  const { data, isPending, isError, error } = useClientServiceRequests();
  const cancelRequest = useCancelServiceRequest();

  const handleCancel = (id: string) => {
    if (window.confirm('¿Desea cancelar esta solicitud?')) {
      cancelRequest.mutate(id);
    }
  };

  return (
    <main className="page">
      <PageHeader
        title="Mis solicitudes"
        action={
          <Link className="btn btn-primary" to="/client/service-requests/new">
            <span className="material-symbols-rounded" aria-hidden="true">
              add
            </span>
            Publicar solicitud
          </Link>
        }
      />
      {isPending && <p className="muted">Consultando sus solicitudes...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {cancelRequest.isError && <Alert tone="error">{getErrorMessage(cancelRequest.error)}</Alert>}
      {data &&
        (data.length === 0 ? (
          <p className="muted">Todavía no ha publicado solicitudes.</p>
        ) : (
          <ServiceRequestList
            requests={data}
            onCancel={handleCancel}
            isCancelling={cancelRequest.isPending}
          />
        ))}
    </main>
  );
};
