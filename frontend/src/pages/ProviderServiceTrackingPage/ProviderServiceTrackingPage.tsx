import { useNavigate, useParams } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import {
  describeStatusUpdateError,
  ServiceActionButtons,
  ServiceContactInfo,
  ServiceProgressBar,
  ServiceSummary,
  useServiceTracking,
  useUpdateServiceStatus,
} from '@/features/services';
import { getErrorMessage } from '@/services/apiError';
import type { ServiceStatus } from '@/utils/serviceStatus';

const FINAL_STATUSES: ServiceStatus[] = ['COMPLETED', 'CANCELLED'];

export const ProviderServiceTrackingPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { data, isPending, isError, error } = useServiceTracking('provider', id);
  const updateStatus = useUpdateServiceStatus(id);

  return (
    <main className="page">
      <PageHeader
        title="Seguimiento del servicio"
        backTo="/service-provider/services"
        backLabel="Volver a servicios contratados"
      />
      {isPending && <p className="muted">Consultando el servicio...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {!isError && data && (
        <>
          <ServiceSummary service={data} />
          <ServiceProgressBar status={data.status} />
          <ServiceContactInfo perspective="provider" service={data} />
          <ServiceActionButtons
            allowedNextStatus={data.allowedNextStatus}
            canCancel={!FINAL_STATUSES.includes(data.status)}
            isSubmitting={updateStatus.isPending}
            errorMessage={updateStatus.isError ? describeStatusUpdateError(updateStatus.error) : null}
            onCancel={() => navigate(`/cancel-service/${id}`)}
            onAdvance={(targetStatus) => updateStatus.mutate(targetStatus)}
          />
        </>
      )}
    </main>
  );
};
