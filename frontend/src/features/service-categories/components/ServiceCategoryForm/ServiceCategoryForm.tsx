import type { FormEvent } from 'react';
import { Alert } from '@/components/Alert/Alert';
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

// wide: the field takes the whole row (name and commission); the two fees share a row.
const FIELDS: { field: ServiceCategoryField; label: string; numeric: boolean; wide: boolean }[] = [
  { field: 'name', label: 'Nombre', numeric: false, wide: true },
  { field: 'minFee', label: 'Tarifa mínima (₡)', numeric: true, wide: false },
  { field: 'maxFee', label: 'Tarifa máxima (₡)', numeric: true, wide: false },
  { field: 'commissionPercentage', label: 'Comisión (%)', numeric: true, wide: true },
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
    <form className="form" onSubmit={handleSubmit} noValidate>
      <div className={styles.grid}>
        {FIELDS.map(({ field, label, numeric, wide }) => {
          const error = errors[field];
          const errorId = `service-category-${field}-error`;
          return (
            <label key={field} className={wide ? `field ${styles.wide}` : 'field'}>
              {label}
              <input
                className="input"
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
                <span id={errorId} className="field-error">
                  {error}
                </span>
              )}
            </label>
          );
        })}
      </div>
      {errorMessage !== null && <Alert tone="error">{errorMessage}</Alert>}
      <div className="actions">
        <button className="btn btn-primary" type="submit" disabled={isSubmitting}>
          <span className="material-symbols-rounded" aria-hidden="true">
            add
          </span>
          {isSubmitting ? 'Creando...' : 'Crear categoría'}
        </button>
      </div>
    </form>
  );
};
