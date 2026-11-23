import {
  ServiceCategoryForm,
  ServiceCategoryList,
  useCreateServiceCategory,
  useDeactivateServiceCategory,
  useServiceCategories,
  useServiceCategoryForm,
} from '@/features/service-categories';
import type { ServiceCategoryResponse } from '@/features/service-categories';
import { getErrorMessage } from '@/services/apiError';

const describePendingRequests = (count: number): string =>
  count === 1
    ? 'Tiene 1 solicitud pendiente'
    : `Tiene ${count} solicitudes pendientes`;

export const ServiceCategoriesPage = () => {
  const { data, isPending, isError, error } = useServiceCategories();
  const createCategory = useCreateServiceCategory();
  const form = useServiceCategoryForm();
  const deactivateCategory = useDeactivateServiceCategory();

  const handleDeactivate = (category: ServiceCategoryResponse) => {
    const message =
      `¿Desea desactivar la categoría "${category.name}"? ` +
      `${describePendingRequests(category.pendingRequestCount)}, que la conservarán; ` +
      'dejará de ofrecerse al publicar solicitudes.';
    if (window.confirm(message)) {
      deactivateCategory.mutate(category.id);
    }
  };

  const handleSubmit = () => {
    if (!form.validate()) {
      // Clears a previous backend message so it does not mix with the field errors.
      createCategory.reset();
      return;
    }
    // On error the typed values are kept, so reset() only runs on success.
    createCategory.mutate(form.toRequest(), { onSuccess: form.reset });
  };

  return (
    <main>
      <h1>Categorías de servicio</h1>

      <section>
        <h2>Nueva categoría</h2>
        <ServiceCategoryForm
          values={form.values}
          errors={form.errors}
          isSubmitting={createCategory.isPending}
          errorMessage={createCategory.isError ? getErrorMessage(createCategory.error) : null}
          onChange={form.changeField}
          onSubmit={handleSubmit}
        />
      </section>

      <section>
        <h2>Categorías registradas</h2>
        {isPending && <p>Consultando las categorías...</p>}
        {isError && <p role="alert">{getErrorMessage(error)}</p>}
        {deactivateCategory.isError && (
          <p role="alert">{getErrorMessage(deactivateCategory.error)}</p>
        )}
        {data && (
          <ServiceCategoryList
            categories={data}
            onDeactivate={handleDeactivate}
            isDeactivating={deactivateCategory.isPending}
          />
        )}
      </section>
    </main>
  );
};
