import type { FormEvent } from 'react';
import type {
  ServiceCategoryField,
  ServiceCategoryFormErrors,
  ServiceCategoryFormValues,
} from '@/features/service-categories/types/service-categories.types';
import styles from './ServiceCategoryForm.module.css';

interface ServiceCategoryFormProps {
  values: ServiceCategoryFormValues;
  errors: ServiceCategoryFormErrors;
  isSubmitting: boolean;
  errorMessage: string | null;
  onChange: (field: ServiceCategoryField, value: string) => void;
  onSubmit: () => void;
}

const FIELDS: { field: ServiceCategoryField; label: string; numeric: boolean }[] = [
  { field: 'name', label: 'Nombre', numeric: false },
  { field: 'minFee', label: 'Tarifa mínima (₡)', numeric: true },
  { field: 'maxFee', label: 'Tarifa máxima (₡)', numeric: true },
  { field: 'commissionPercentage', label: 'Comisión (%)', numeric: true },
];

export const ServiceCategoryForm = ({
  values,
  errors,
  isSubmitting,
  errorMessage,
  onChange,
  onSubmit,
}: ServiceCategoryFormProps) => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    // noValidate: the messages of validateServiceCategory replace the browser ones.
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      {FIELDS.map(({ field, label, numeric }) => {
        const error = errors[field];
        const errorId = `service-category-${field}-error`;
        return (
          <label key={field} className={styles.field}>
            {label}
            <input
              className={styles.input}
              type={numeric ? 'number' : 'text'}
              step={numeric ? 'any' : undefined}
              inputMode={numeric ? 'decimal' : undefined}
              name={field}
              value={values[field]}
              aria-invalid={error !== undefined}
              aria-describedby={error !== undefined ? errorId : undefined}
              onChange={(event) => onChange(field, event.target.value)}
            />
            {error !== undefined && (
              <span id={errorId} className={styles.fieldError}>
                {error}
              </span>
            )}
          </label>
        );
      })}
      {errorMessage !== null && (
        <p className={styles.error} role="alert">
          {errorMessage}
        </p>
      )}
      <button className={styles.button} type="submit" disabled={isSubmitting}>
        {isSubmitting ? 'Creando...' : 'Crear categoría'}
      </button>
    </form>
  );
};
