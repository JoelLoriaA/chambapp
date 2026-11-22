import { Link } from 'react-router-dom';
import {
  ServiceRequestList,
  useCancelServiceRequest,
  useClientServiceRequests,
} from '@/features/service-requests';
import { getErrorMessage } from '@/services/apiError';
import styles from './MyServiceRequestsPage.module.css';

export const MyServiceRequestsPage = () => {
  const { data, isPending, isError, error } = useClientServiceRequests();
  const cancelRequest = useCancelServiceRequest();

  const handleCancel = (id: string) => {
    if (window.confirm('¿Desea cancelar esta solicitud?')) {
      cancelRequest.mutate(id);
    }
  };

  return (
    <main>
      <h1>Mis solicitudes</h1>
      <Link to="/client/service-requests/new">Publicar solicitud</Link>
      {isPending && <p>Consultando sus solicitudes...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(error)}
        </p>
      )}
      {cancelRequest.isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(cancelRequest.error)}
        </p>
      )}
      {data &&
        (data.length === 0 ? (
          <p>Todavía no ha publicado solicitudes.</p>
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
