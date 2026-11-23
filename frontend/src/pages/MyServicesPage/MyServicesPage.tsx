import { Link } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import { ServiceList, useClientServices } from '@/features/service-hiring';
import { getErrorMessage } from '@/services/apiError';

export const MyServicesPage = () => {
  const { data, isPending, isError, error } = useClientServices();

  return (
    <main className="page">
      <PageHeader
        title="Mis servicios"
        action={
          <Link className="btn btn-secondary" to="/client/service-requests">
            <span className="material-symbols-rounded" aria-hidden="true">
              receipt_long
            </span>
            Mis solicitudes
          </Link>
        }
      />
      {isPending && <p className="muted">Consultando sus servicios...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {data &&
        (data.length === 0 ? (
          <p className="muted">Todavía no tiene servicios contratados.</p>
        ) : (
          <ServiceList perspective="client" services={data} />
        ))}
    </main>
  );
};
