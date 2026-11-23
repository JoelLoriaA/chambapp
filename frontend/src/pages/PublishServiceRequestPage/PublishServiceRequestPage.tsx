import { useNavigate } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';
import {
  ServiceRequestConfirmation,
  ServiceRequestForm,
  toCreateServiceRequestRequest,
  useActiveServiceCategories,
  useCreateServiceRequest,
  useProvinces,
  useServiceRequestForm,
} from '@/features/service-requests';
import { getErrorMessage } from '@/services/apiError';

export const PublishServiceRequestPage = () => {
  const navigate = useNavigate();
  const categoriesQuery = useActiveServiceCategories();
  const provincesQuery = useProvinces();
  const createRequest = useCreateServiceRequest();
  const categories = categoriesQuery.data ?? [];
  const form = useServiceRequestForm(categories);

  const handleSubmit = () => {
    if (form.validate()) {
      createRequest.mutate(toCreateServiceRequestRequest(form.values));
    }
  };

  const handleCancel = () => {
    form.reset();
    navigate('/client');
  };

  if (categoriesQuery.isPending || provincesQuery.isPending) {
    return (
      <main className="page page--narrow">
        <p className="muted">Consultando las categorías...</p>
      </main>
    );
  }

  if (categoriesQuery.isError || provincesQuery.isError) {
    return (
      <main className="page page--narrow">
        <Alert tone="error">{getErrorMessage(categoriesQuery.error ?? provincesQuery.error)}</Alert>
      </main>
    );
  }

  if (createRequest.data) {
    return (
      <main className="page page--narrow">
        <ServiceRequestConfirmation
          request={createRequest.data}
          onViewRequests={() => navigate('/client/service-requests')}
        />
      </main>
    );
  }

  return (
    <main className="page page--narrow">
      <h1>Publicar solicitud</h1>
      {categories.length === 0 ? (
        <Alert tone="error">
          No hay categorías activas; por ahora no se pueden publicar solicitudes.
        </Alert>
      ) : (
        <Card>
          <ServiceRequestForm
            categories={categories}
            provinces={provincesQuery.data}
            values={form.values}
            errors={form.errors}
            selectedRange={form.selectedRange}
            isSubmitting={createRequest.isPending}
            onChange={form.changeField}
            onSubmit={handleSubmit}
            onCancel={handleCancel}
          />
        </Card>
      )}
      {createRequest.isError && <Alert tone="error">{getErrorMessage(createRequest.error)}</Alert>}
    </main>
  );
};
