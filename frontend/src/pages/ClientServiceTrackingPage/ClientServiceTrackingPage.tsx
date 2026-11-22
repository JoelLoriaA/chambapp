import { useEffect, useRef } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ServiceActionButtons,
  ServiceContactInfo,
  ServiceProgressBar,
  ServiceSummary,
  useServiceTracking,
} from '@/features/services';
import { getErrorMessage } from '@/services/apiError';
import { useNotifications } from '@/stores/useNotifications';
import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';
import styles from './ClientServiceTrackingPage.module.css';

const FINAL_STATUSES: ServiceStatus[] = ['COMPLETED', 'CANCELLED'];

export const ClientServiceTrackingPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { notify } = useNotifications();
  const { data, isPending, isError, error } = useServiceTracking('client', id);
  const lastSeen = useRef<{ id: string; status: ServiceStatus } | null>(null);

  const status = data?.status;
  const requestNumber = data?.requestNumber;

  // In-app notice (FR-008) when polling brings a status different from the one already shown.
  useEffect(() => {
    if (!status) {
      return;
    }
    const previous = lastSeen.current;
    if (previous && previous.id === id && previous.status !== status) {
      notify(`El servicio ${requestNumber} cambió a «${SERVICE_STATUS_LABELS[status]}».`);
    }
    lastSeen.current = { id, status };
  }, [id, status, requestNumber, notify]);

  return (
    <main>
      <h1>Seguimiento del servicio</h1>
      <Link to="/client/services">Volver a mis servicios</Link>
      {isPending && <p>Consultando el servicio...</p>}
      {isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(error)}
        </p>
      )}
      {!isError && data && (
        <>
          <ServiceSummary service={data} />
          <ServiceProgressBar status={data.status} />
          <ServiceContactInfo perspective="client" service={data} />
          <ServiceActionButtons
            allowedNextStatus={data.allowedNextStatus}
            canCancel={!FINAL_STATUSES.includes(data.status)}
            isSubmitting={false}
            errorMessage={null}
            onCancel={() => navigate(`/cancel-service/${id}`)}
          />
          {data.status === 'COMPLETED' && (
            <section className={styles.rating}>
              <button type="button" disabled>
                Calificar servicio
              </button>
              <p>La calificación del servicio se habilita con el CU-06.</p>
            </section>
          )}
        </>
      )}
    </main>
  );
};
