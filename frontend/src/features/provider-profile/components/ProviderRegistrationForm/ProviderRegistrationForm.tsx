import type { FormEvent } from 'react';
import { Card } from '@/components/Card/Card';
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

interface FieldDefinition {
  field: TextField;
  label: string;
  type: string;
  autoComplete: string;
  maxLength: number;
}

// Grouped as in the CU-02 prototype: personal data first, then the bank account.
const PERSONAL_FIELDS: FieldDefinition[] = [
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
];

const BANK_FIELDS: FieldDefinition[] = [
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

  const renderField = ({ field, label, type, autoComplete, maxLength }: FieldDefinition) => {
    const error = errors[field];
    const errorId = `provider-${field}-error`;

    return (
      <label key={field} className="field">
        {label}
        <input
          className="input"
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
          <span id={errorId} className="field-error" role="alert">
            {error}
          </span>
        )}
      </label>
    );
  };

  return (
    <form className="form" onSubmit={handleSubmit} noValidate>
      <Card title="Datos personales" icon="person">
        {PERSONAL_FIELDS.map(renderField)}
      </Card>

      <Card title="Datos bancarios" icon="account_balance">
        {BANK_FIELDS.map(renderField)}
      </Card>

      <Card title="Servicio y cobertura" icon="handyman">
        <fieldset className={styles.group}>
          <legend className={styles.legend}>Categorías de servicio</legend>
          <div className={styles.options}>
            {categories.map((category) => (
              <label key={category.id} className="check">
                <input
                  type="checkbox"
                  checked={values.categoryIds.includes(category.id)}
                  onChange={() => onToggleCategory(category.id)}
                />
                {category.name}
              </label>
            ))}
          </div>
          {errors.categoryIds !== undefined && (
            <span className="field-error" role="alert">
              {errors.categoryIds}
            </span>
          )}
        </fieldset>

        <fieldset className={styles.group}>
          <legend className={styles.legend}>Zona de cobertura (cantones)</legend>
          {provinces.map((province) => (
            <div key={province.id} className={styles.province}>
              <span className={styles.provinceName}>
                <span className="material-symbols-rounded" aria-hidden="true">
                  location_on
                </span>
                {province.name}
              </span>
              <div className={styles.options}>
                {province.cantons.map((canton) => (
                  <label key={canton.id} className="check">
                    <input
                      type="checkbox"
                      checked={values.cantonIds.includes(canton.id)}
                      onChange={() => onToggleCanton(canton.id)}
                    />
                    {canton.name}
                  </label>
                ))}
              </div>
            </div>
          ))}
          {errors.cantonIds !== undefined && (
            <span className="field-error" role="alert">
              {errors.cantonIds}
            </span>
          )}
        </fieldset>
      </Card>

      <div className="actions">
        <button className="btn btn-primary" type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Registrando...' : 'Registrarme'}
        </button>
        <button className="btn btn-secondary" type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
};
