import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import { ServiceList, useProviderServices } from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';

export const ProviderServicesPage = () => {
  const { data, isPending, isError, error } = useProviderServices();

  return (
    <main className="page">
      <PageHeader title="Servicios contratados" />
      {isPending && <p className="muted">Consultando sus servicios...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {data &&
        (data.length === 0 ? (
          <p className="muted">Todavía no le han contratado servicios.</p>
        ) : (
          <ServiceList perspective="provider" services={data} />
        ))}
    </main>
  );
};
