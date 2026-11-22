import {
  ServiceCategoryForm,
  ServiceCategoryList,
  useCreateServiceCategory,
  useServiceCategories,
  useServiceCategoryForm,
} from '@/features/service-categories';
import { getErrorMessage } from '@/services/apiError';

export const ServiceCategoriesPage = () => {
  const { data, isPending, isError, error } = useServiceCategories();
  const createCategory = useCreateServiceCategory();
  const form = useServiceCategoryForm();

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
        {data && <ServiceCategoryList categories={data} />}
      </section>
    </main>
  );
};
