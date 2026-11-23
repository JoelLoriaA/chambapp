import { useParams } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import { useSession } from '@/stores/useSession';

// Placeholder until CU-15 (cancel service) is built.
export const CancelServicePlaceholderPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const { session } = useSession();
  const trackingPath =
    session?.role === 'SERVICE_PROVIDER'
      ? `/service-provider/services/${id}/tracking`
      : `/client/services/${id}/tracking`;

  return (
    <main className="page">
      <PageHeader
        title="Cancelar servicio"
        backTo={trackingPath}
        backLabel="Volver al seguimiento"
      />
      <Alert tone="info">Funcionalidad en desarrollo (CU-15)</Alert>
    </main>
  );
};
