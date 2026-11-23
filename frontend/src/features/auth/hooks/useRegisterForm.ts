import { useState } from 'react';
import type { RegisterClientAccountRequest } from '@/features/auth/types/auth.types';

type RegisterField = keyof RegisterClientAccountRequest;
type RegisterFormErrors = Partial<Record<RegisterField, string>>;

const EMPTY_VALUES: RegisterClientAccountRequest = {
  fullName: '',
  phone: '',
  email: '',
  password: '',
};

const MISSING_MESSAGES: Record<RegisterField, string> = {
  fullName: 'Falta el nombre completo',
  phone: 'Falta el teléfono',
  email: 'Falta el correo electrónico',
  password: 'Falta la contraseña',
};

const PASSWORD_FORMAT_MESSAGE =
  'La contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número';

export const useRegisterForm = () => {
  const [values, setValues] = useState<RegisterClientAccountRequest>(EMPTY_VALUES);
  const [errors, setErrors] = useState<RegisterFormErrors>({});

  const changeField = (field: RegisterField, value: string) => {
    setValues((current) => ({ ...current, [field]: value }));
    setErrors((current) => {
      if (current[field] === undefined) {
        return current;
      }
      const next = { ...current };
      delete next[field];
      return next;
    });
  };

  const validate = (): boolean => {
    const found: RegisterFormErrors = {};

    if (values.fullName === '') {
      found.fullName = MISSING_MESSAGES.fullName;
    }
    if (values.phone === '') {
      found.phone = MISSING_MESSAGES.phone;
    }
    if (values.email === '') {
      found.email = MISSING_MESSAGES.email;
    }
    if (values.password === '') {
      found.password = MISSING_MESSAGES.password;
    } else if (
      values.password.length < 8 ||
      !/[a-zA-Z]/.test(values.password) ||
      !/[0-9]/.test(values.password)
    ) {
      found.password = PASSWORD_FORMAT_MESSAGE;
    }

    setErrors(found);
    return Object.keys(found).length === 0;
  };

  const reset = () => {
    setValues(EMPTY_VALUES);
    setErrors({});
  };

  return { values, errors, changeField, validate, reset };
};
