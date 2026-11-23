import { Link } from 'react-router-dom';
import { AvailableRequestList, getReplyErrorMessage, useAvailableServiceRequests } from '@/features/service-replies';
import styles from './AvailableServiceRequestsPage.module.css';

export const AvailableServiceRequestsPage = () => {
  const { data, isPending, isError, error } = useAvailableServiceRequests();

  return (
    <main>
      <h1>Solicitudes disponibles</h1>
      <Link to="/service-provider">Volver al inicio</Link>
      {isPending && <p>Consultando las solicitudes...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getReplyErrorMessage(error)}
        </p>
      )}
      {data && <AvailableRequestList requests={data} />}
    </main>
  );
};
