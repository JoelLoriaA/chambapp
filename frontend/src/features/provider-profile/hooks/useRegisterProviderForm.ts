import { useState } from 'react';
import type { RegisterServiceProviderRequest } from '@/features/provider-profile/types/provider-profile.types';

export type TextField = Exclude<keyof RegisterServiceProviderRequest, 'categoryIds' | 'cantonIds'>;
export type ProviderFormField = keyof RegisterServiceProviderRequest;
export type ProviderFormErrors = Partial<Record<ProviderFormField, string>>;

const EMPTY_VALUES: RegisterServiceProviderRequest = {
  fullName: '',
  identificationNumber: '',
  phone: '',
  email: '',
  password: '',
  bankAccountIban: '',
  categoryIds: [],
  cantonIds: [],
};

const MISSING_MESSAGES: Record<ProviderFormField, string> = {
  fullName: 'Falta el nombre completo',
  identificationNumber: 'Falta el número de identificación',
  phone: 'Falta el teléfono',
  email: 'Falta el correo electrónico',
  password: 'Falta la contraseña',
  bankAccountIban: 'Falta la cuenta bancaria',
  categoryIds: 'Debe elegir al menos una categoría',
  cantonIds: 'Debe elegir al menos un cantón',
};

const PASSWORD_FORMAT_MESSAGE =
  'La contraseña debe tener al menos 8 caracteres e incluir al menos una letra y un número';
const IDENTIFICATION_FORMAT_MESSAGE = 'El número de cédula debe tener 9 dígitos';
const IBAN_FORMAT_MESSAGE = 'La cuenta IBAN debe iniciar con CR seguido de 20 dígitos';

const MIN_PASSWORD_LENGTH = 8;
const IDENTIFICATION_PATTERN = /^[0-9]{9}$/;
const IBAN_PATTERN = /^CR[0-9]{20}$/;

const toggleId = (ids: string[], id: string): string[] =>
  ids.includes(id) ? ids.filter((current) => current !== id) : [...ids, id];

export const useRegisterProviderForm = () => {
  const [values, setValues] = useState<RegisterServiceProviderRequest>(EMPTY_VALUES);
  const [errors, setErrors] = useState<ProviderFormErrors>({});

  const clearError = (field: ProviderFormField) => {
    setErrors((current) => {
      if (current[field] === undefined) {
        return current;
      }
      const next = { ...current };
      delete next[field];
      return next;
    });
  };

  const changeField = (field: TextField, value: string) => {
    setValues((current) => ({ ...current, [field]: value }));
    clearError(field);
  };

  const toggleCategory = (categoryId: string) => {
    setValues((current) => ({ ...current, categoryIds: toggleId(current.categoryIds, categoryId) }));
    clearError('categoryIds');
  };

  const toggleCanton = (cantonId: string) => {
    setValues((current) => ({ ...current, cantonIds: toggleId(current.cantonIds, cantonId) }));
    clearError('cantonIds');
  };

  // The server revalidates everything; this only gives quick feedback, in the order of the use case.
  const validate = (): boolean => {
    const found: ProviderFormErrors = {};
    const identification = values.identificationNumber.trim().replace(/-/g, '');
    const iban = values.bankAccountIban.replace(/\s/g, '').toUpperCase();

    if (values.fullName.trim() === '') {
      found.fullName = MISSING_MESSAGES.fullName;
    }
    if (values.identificationNumber.trim() === '') {
      found.identificationNumber = MISSING_MESSAGES.identificationNumber;
    } else if (!IDENTIFICATION_PATTERN.test(identification)) {
      found.identificationNumber = IDENTIFICATION_FORMAT_MESSAGE;
    }
    if (values.phone.trim() === '') {
      found.phone = MISSING_MESSAGES.phone;
    }
    if (values.email.trim() === '') {
      found.email = MISSING_MESSAGES.email;
    }
    if (values.password === '') {
      found.password = MISSING_MESSAGES.password;
    } else if (
      values.password.length < MIN_PASSWORD_LENGTH ||
      !/[a-zA-Z]/.test(values.password) ||
      !/[0-9]/.test(values.password)
    ) {
      found.password = PASSWORD_FORMAT_MESSAGE;
    }
    if (values.bankAccountIban.trim() === '') {
      found.bankAccountIban = MISSING_MESSAGES.bankAccountIban;
    } else if (!IBAN_PATTERN.test(iban)) {
      found.bankAccountIban = IBAN_FORMAT_MESSAGE;
    }
    if (values.categoryIds.length === 0) {
      found.categoryIds = MISSING_MESSAGES.categoryIds;
    }
    if (values.cantonIds.length === 0) {
      found.cantonIds = MISSING_MESSAGES.cantonIds;
    }

    setErrors(found);
    return Object.keys(found).length === 0;
  };

  const reset = () => {
    setValues(EMPTY_VALUES);
    setErrors({});
  };

  return { values, errors, changeField, toggleCategory, toggleCanton, validate, reset };
};
