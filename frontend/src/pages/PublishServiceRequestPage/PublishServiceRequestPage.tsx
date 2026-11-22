import { useNavigate } from 'react-router-dom';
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
import styles from './PublishServiceRequestPage.module.css';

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
    return <p>Consultando las categorías...</p>;
  }

  if (categoriesQuery.isError || provincesQuery.isError) {
    return (
      <p className={styles.error} role="alert">
        {getErrorMessage(categoriesQuery.error ?? provincesQuery.error)}
      </p>
    );
  }

  if (createRequest.data) {
    return (
      <main>
        <ServiceRequestConfirmation
          request={createRequest.data}
          onViewRequests={() => navigate('/client/service-requests')}
        />
      </main>
    );
  }

  return (
    <main>
      <h1>Publicar solicitud</h1>
      {categories.length === 0 ? (
        <p role="alert">No hay categorías activas; por ahora no se pueden publicar solicitudes.</p>
      ) : (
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
      )}
      {createRequest.isError && (
        <p className={styles.error} role="alert">
          {getErrorMessage(createRequest.error)}
        </p>
      )}
    </main>
  );
};
