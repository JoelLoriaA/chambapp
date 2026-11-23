import type { FormEvent } from 'react';
import type {
  ProviderFormErrors,
  TextField,
} from '@/features/provider-profile/hooks/useRegisterProviderForm';
import type {
  Province,
  PublicServiceCategory,
  RegisterServiceProviderRequest,
} from '@/features/provider-profile/types/provider-profile.types';
import styles from './ProviderRegistrationForm.module.css';

interface ProviderRegistrationFormProps {
  values: RegisterServiceProviderRequest;
  errors: ProviderFormErrors;
  categories: PublicServiceCategory[];
  provinces: Province[];
  isSubmitting: boolean;
  onChange: (field: TextField, value: string) => void;
  onToggleCategory: (categoryId: string) => void;
  onToggleCanton: (cantonId: string) => void;
  onSubmit: () => void;
  onCancel: () => void;
}

const FIELDS: {
  field: TextField;
  label: string;
  type: string;
  autoComplete: string;
  maxLength: number;
}[] = [
  { field: 'fullName', label: 'Nombre completo', type: 'text', autoComplete: 'name', maxLength: 150 },
  {
    field: 'identificationNumber',
    label: 'Número de cédula',
    type: 'text',
    autoComplete: 'off',
    maxLength: 11,
  },
  { field: 'phone', label: 'Teléfono', type: 'tel', autoComplete: 'tel', maxLength: 20 },
  {
    field: 'email',
    label: 'Correo electrónico',
    type: 'email',
    autoComplete: 'email',
    maxLength: 254,
  },
  {
    field: 'password',
    label: 'Contraseña',
    type: 'password',
    autoComplete: 'new-password',
    maxLength: 64,
  },
  {
    field: 'bankAccountIban',
    label: 'Cuenta bancaria (IBAN)',
    type: 'text',
    autoComplete: 'off',
    maxLength: 30,
  },
];

export const ProviderRegistrationForm = ({
  values,
  errors,
  categories,
  provinces,
  isSubmitting,
  onChange,
  onToggleCategory,
  onToggleCanton,
  onSubmit,
  onCancel,
}: ProviderRegistrationFormProps) => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      {FIELDS.map(({ field, label, type, autoComplete, maxLength }) => {
        const error = errors[field];
        const errorId = `provider-${field}-error`;

        return (
          <label key={field} className={styles.field}>
            {label}
            <input
              className={styles.input}
              type={type}
              name={field}
              autoComplete={autoComplete}
              maxLength={maxLength}
              required
              value={values[field]}
              aria-invalid={error !== undefined}
              aria-describedby={error !== undefined ? errorId : undefined}
              onChange={(event) => onChange(field, event.target.value)}
            />
            {error !== undefined && (
              <span id={errorId} className={styles.fieldError} role="alert">
                {error}
              </span>
            )}
          </label>
        );
      })}

      <fieldset className={styles.group}>
        <legend>Categorías de servicio</legend>
        {categories.map((category) => (
          <label key={category.id} className={styles.option}>
            <input
              type="checkbox"
              checked={values.categoryIds.includes(category.id)}
              onChange={() => onToggleCategory(category.id)}
            />
            {category.name}
          </label>
        ))}
        {errors.categoryIds !== undefined && (
          <span className={styles.fieldError} role="alert">
            {errors.categoryIds}
          </span>
        )}
      </fieldset>

      <fieldset className={styles.group}>
        <legend>Zona de cobertura (cantones)</legend>
        {provinces.map((province) => (
          <div key={province.id} className={styles.province}>
            <strong>{province.name}</strong>
            {province.cantons.map((canton) => (
              <label key={canton.id} className={styles.option}>
                <input
                  type="checkbox"
                  checked={values.cantonIds.includes(canton.id)}
                  onChange={() => onToggleCanton(canton.id)}
                />
                {canton.name}
              </label>
            ))}
          </div>
        ))}
        {errors.cantonIds !== undefined && (
          <span className={styles.fieldError} role="alert">
            {errors.cantonIds}
          </span>
        )}
      </fieldset>

      <div className={styles.actions}>
        <button className={styles.submitButton} type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Registrando...' : 'Registrarme'}
        </button>
        <button className={styles.cancelButton} type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
};
