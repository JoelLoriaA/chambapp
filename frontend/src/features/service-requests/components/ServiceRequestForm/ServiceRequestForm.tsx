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
  message ? <span className="field-error">{message}</span> : null;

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
    <form className="form" onSubmit={handleSubmit} noValidate>
      <label className="field">
        Categoría
        <select
          className="input"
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
          <span className="material-symbols-rounded" aria-hidden="true">
            payments
          </span>
          <span>
            Tarifa estimada:{' '}
            <span className="amount">
              {formatFeeRange(selectedRange.minFee, selectedRange.maxFee)}
            </span>
          </span>
        </p>
      )}

      <div className={styles.location}>
        <label className="field">
          Provincia
          <select
            className="input"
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

        <label className="field">
          Cantón
          <select
            className="input"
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
      </div>

      <label className="field">
        Detalle de la dirección
        <input
          className="input"
          type="text"
          value={values.addressDetail}
          onChange={(event) => onChange('addressDetail', event.target.value)}
        />
        <FieldError message={errors.addressDetail} />
      </label>

      <label className="field">
        Descripción
        <textarea
          className="input"
          rows={4}
          value={values.description}
          onChange={(event) => onChange('description', event.target.value)}
        />
        <FieldError message={errors.description} />
      </label>

      <p className={styles.payment}>
        <span className="material-symbols-rounded" aria-hidden="true">
          payments
        </span>
        <span>
          Método de pago: <strong>Efectivo</strong>
        </span>
      </p>

      <div className="actions">
        <button className="btn btn-primary" type="submit" disabled={isSubmitting}>
          <span className="material-symbols-rounded" aria-hidden="true">
            send
          </span>
          Publicar solicitud
        </button>
        <button className="btn btn-secondary" type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
};
