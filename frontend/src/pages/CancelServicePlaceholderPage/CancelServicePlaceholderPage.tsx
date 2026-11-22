import { Link, useParams } from 'react-router-dom';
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
    <main>
      <h1>Cancelar servicio</h1>
      <p>Funcionalidad en desarrollo (CU-15)</p>
      <Link to={trackingPath}>Volver al seguimiento</Link>
    </main>
  );
};
