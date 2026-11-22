import { useState } from 'react';
import type {
  CreateServiceCategoryRequest,
  ServiceCategoryField,
  ServiceCategoryFormErrors,
  ServiceCategoryFormValues,
} from '@/features/service-categories/types/service-categories.types';

const MAX_NAME_LENGTH = 80;
const MAX_DECIMALS = 2;
const MAX_COMMISSION = 100;

const EMPTY_VALUES: ServiceCategoryFormValues = {
  name: '',
  minFee: '',
  maxFee: '',
  commissionPercentage: '',
};

const MISSING_MESSAGES: Record<ServiceCategoryField, string> = {
  name: 'Falta el nombre',
  minFee: 'Falta la tarifa mínima',
  maxFee: 'Falta la tarifa máxima',
  commissionPercentage: 'Falta el porcentaje de comisión',
};

const NAME_TOO_LONG = 'El nombre no puede tener más de 80 caracteres';
const TOO_MANY_DECIMALS = 'Las tarifas y el porcentaje de comisión admiten como máximo 2 decimales';
const INVALID_MIN_FEE = 'La tarifa mínima debe ser mayor que ₡0';
const INVALID_FEE_RANGE = 'La tarifa máxima no puede ser menor que la tarifa mínima';
const COMMISSION_OUT_OF_RANGE = 'El porcentaje de comisión debe estar entre 0 % y 100 %';

const NUMERIC_FIELDS = ['minFee', 'maxFee', 'commissionPercentage'] as const;

const toNumberOrNull = (value: string): number | null => {
  const trimmed = value.trim();
  if (trimmed === '') {
    return null;
  }
  const parsed = Number(trimmed);
  return Number.isFinite(parsed) ? parsed : null;
};

// Same rule as the backend (stripTrailingZeros().scale() > 2): 35000.50 passes, 35000.555 fails.
const hasTooManyDecimals = (value: string): boolean => {
  const [, decimals = ''] = value.trim().split('.');
  return decimals.replace(/0+$/, '').length > MAX_DECIMALS;
};

// Mirrors rules 2 to 7 of research.md D-03; returns the first failing rule of each field.
export const validateServiceCategory = (
  data: ServiceCategoryFormValues,
): ServiceCategoryFormErrors => {
  const errors: ServiceCategoryFormErrors = {};

  if (data.name.trim() === '') {
    errors.name = MISSING_MESSAGES.name;
  } else if (data.name.trim().length > MAX_NAME_LENGTH) {
    errors.name = NAME_TOO_LONG;
  }

  for (const field of NUMERIC_FIELDS) {
    if (toNumberOrNull(data[field]) === null) {
      errors[field] = MISSING_MESSAGES[field];
    } else if (hasTooManyDecimals(data[field])) {
      errors[field] = TOO_MANY_DECIMALS;
    }
  }

  const minFee = toNumberOrNull(data.minFee);
  const maxFee = toNumberOrNull(data.maxFee);
  const commission = toNumberOrNull(data.commissionPercentage);

  if (!errors.minFee && minFee !== null && minFee <= 0) {
    errors.minFee = INVALID_MIN_FEE;
  }
  if (!errors.minFee && !errors.maxFee && minFee !== null && maxFee !== null && maxFee < minFee) {
    errors.maxFee = INVALID_FEE_RANGE;
  }
  if (
    !errors.commissionPercentage &&
    commission !== null &&
    (commission < 0 || commission > MAX_COMMISSION)
  ) {
    errors.commissionPercentage = COMMISSION_OUT_OF_RANGE;
  }

  return errors;
};

export const useServiceCategoryForm = () => {
  const [values, setValues] = useState<ServiceCategoryFormValues>(EMPTY_VALUES);
  const [errors, setErrors] = useState<ServiceCategoryFormErrors>({});

  const changeField = (field: ServiceCategoryField, value: string) =>
    setValues((current) => ({ ...current, [field]: value }));

  const validate = (): boolean => {
    const found = validateServiceCategory(values);
    setErrors(found);
    return Object.keys(found).length === 0;
  };

  const toRequest = (): CreateServiceCategoryRequest => ({
    name: values.name.trim(),
    minFee: toNumberOrNull(values.minFee),
    maxFee: toNumberOrNull(values.maxFee),
    commissionPercentage: toNumberOrNull(values.commissionPercentage),
  });

  const reset = () => {
    setValues(EMPTY_VALUES);
    setErrors({});
  };

  return { values, errors, changeField, validate, toRequest, reset };
};
