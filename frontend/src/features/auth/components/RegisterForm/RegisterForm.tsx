import type { FormEvent } from 'react';
import type { RegisterClientAccountRequest } from '@/features/auth/types/auth.types';
import styles from './RegisterForm.module.css';

interface RegisterFormProps {
  values: RegisterClientAccountRequest;
  errors: Partial<Record<keyof RegisterClientAccountRequest, string>>;
  isSubmitting: boolean;
  onChange: (field: keyof RegisterClientAccountRequest, value: string) => void;
  onSubmit: () => void;
  onCancel: () => void;
}

const FIELDS: {
  field: keyof RegisterClientAccountRequest;
  label: string;
  type: string;
  autoComplete: string;
  maxLength: number;
}[] = [
  {
    field: 'fullName',
    label: 'Nombre completo',
    type: 'text',
    autoComplete: 'name',
    maxLength: 150,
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

export const RegisterForm = ({
  values,
  errors,
  isSubmitting,
  onChange,
  onSubmit,
  onCancel,
}: RegisterFormProps) => {
  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    onSubmit();
  };

  return (
    <form className={styles.form} onSubmit={handleSubmit} noValidate>
      {FIELDS.map(({ field, label, type, autoComplete, maxLength }) => {
        const error = errors[field];
        const errorId = `register-${field}-error`;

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
      <div className={styles.actions}>
        <button className={styles.submitButton} type="submit" disabled={isSubmitting}>
          {isSubmitting ? 'Creando cuenta...' : 'Crear cuenta'}
        </button>
        <button className={styles.cancelButton} type="button" onClick={onCancel}>
          Cancelar
        </button>
      </div>
    </form>
  );
};
