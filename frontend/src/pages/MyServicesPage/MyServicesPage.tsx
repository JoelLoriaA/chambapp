import { Link } from 'react-router-dom';
import { ServiceList, useClientServices } from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';
import styles from './MyServicesPage.module.css';

export const MyServicesPage = () => {
  const { data, isPending, isError, error } = useClientServices();

  return (
    <main>
      <h1>Mis servicios</h1>
      <Link to="/client/service-requests">Mis solicitudes</Link>
      {isPending && <p>Consultando sus servicios...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(error)}
        </p>
      )}
      {data &&
        (data.length === 0 ? (
          <p>Todavía no tiene servicios contratados.</p>
        ) : (
          <ServiceList perspective="client" services={data} />
        ))}
    </main>
  );
};
