import { ServiceList, useProviderServices } from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';
import styles from './ProviderServicesPage.module.css';

export const ProviderServicesPage = () => {
  const { data, isPending, isError, error } = useProviderServices();

  return (
    <main>
      <h1>Servicios contratados</h1>
      {isPending && <p>Consultando sus servicios...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(error)}
        </p>
      )}
      {data &&
        (data.length === 0 ? (
          <p>Todavía no le han contratado servicios.</p>
        ) : (
          <ServiceList perspective="provider" services={data} />
        ))}
    </main>
  );
};
