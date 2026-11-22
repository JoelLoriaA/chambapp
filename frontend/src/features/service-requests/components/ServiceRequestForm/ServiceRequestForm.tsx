import type { FormEvent } from 'react';
import type {
  ActiveServiceCategory,
  FeeRange,
  Province,
  ServiceRequestFormErrors,
  ServiceRequestFormField,
  ServiceRequestFormValues,
} from '@/features/service-requests/types/service-requests.types';
import { formatFeeRange } from '@/utils/formatColones';
import styles from './ServiceRequestForm.module.css';

interface ServiceRequestFormProps {
  categories: ActiveServiceCategory[];
  provinces: Province[];
  values: ServiceRequestFormValues;
  errors: ServiceRequestFormErrors;
  selectedRange: FeeRange | null;
  isSubmitting: boolean;
  onChange: (field: ServiceRequestFormField, value: string) => void;
  onSubmit: () => void;
  onCancel: () => void;
}

const FieldError = ({ message }: { message: string | undefined }) =>
  message ? <span className={styles.error}>{message}</span> : null;

export const ServiceRequestForm = ({
  categories,
  provinces,
  values,
  errors,
  selectedRange,
  isSubmitting,
  onChange,
  onSubmit,
  onCancel,
}: ServiceRequestFormProps) => {
  const cantons = provinces.find((p) => p.id === values.provinceId)?.cantons ?? [];

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      <label className={styles.field}>
        Categoría
        <select
          className={styles.input}
          value={values.categoryId}
          onChange={(event) => onChange('categoryId', event.target.value)}
        >
          <option value="">Elija una categoría</option>
          {categories.map((category) => (
            <option key={category.id} value={category.id}>
              {category.name}
            </option>
          ))}
        </select>
        <FieldError message={errors.categoryId} />
      </label>

      {selectedRange && (
        <p className={styles.range}>
          Tarifa estimada: {formatFeeRange(selectedRange.minFee, selectedRange.maxFee)}
        </p>
      )}

      <label className={styles.field}>
        Provincia
        <select
          className={styles.input}
          value={values.provinceId}
          onChange={(event) => onChange('provinceId', event.target.value)}
        >
          <option value="">Elija una provincia</option>
          {provinces.map((province) => (
            <option key={province.id} value={province.id}>
              {province.name}
            </option>
          ))}
        </select>
      </label>

      <label className={styles.field}>
        Cantón
        <select
          className={styles.input}
          value={values.cantonId}
          disabled={!values.provinceId}
          onChange={(event) => onChange('cantonId', event.target.value)}
        >
          <option value="">Elija un cantón</option>
          {cantons.map((canton) => (
            <option key={canton.id} value={canton.id}>
              {canton.name}
            </option>
          ))}
        </select>
        <FieldError message={errors.cantonId} />
      </label>

      <label className={styles.field}>
        Detalle de la dirección
        <input
          className={styles.input}
          type="text"
          value={values.addressDetail}
          onChange={(event) => onChange('addressDetail', event.target.value)}
        />
        <FieldError message={errors.addressDetail} />
      </label>

      <label className={styles.field}>
        Descripción
        <textarea
          className={styles.input}
          rows={4}
          value={values.description}
          onChange={(event) => onChange('description', event.target.value)}
        />
        <FieldError message={errors.description} />
      </label>

      <p className={styles.payment}>
        Método de pago: <strong>Efectivo</strong>
      </p>

      <div className={styles.actions}>
        <button className={styles.primary} type="submit" disabled={isSubmitting}>
          Publicar solicitud
        </button>
        <button className={styles.secondary} type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
};
