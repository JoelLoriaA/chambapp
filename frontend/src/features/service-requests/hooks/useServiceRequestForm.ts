import { useState } from 'react';
import type {
  ActiveServiceCategory,
  CreateServiceRequestRequest,
  FeeRange,
  ServiceRequestFormErrors,
  ServiceRequestFormField,
  ServiceRequestFormValues,
} from '@/features/service-requests/types/service-requests.types';

const MAX_ADDRESS_DETAIL_LENGTH = 200;
const MAX_DESCRIPTION_LENGTH = 500;

const EMPTY_VALUES: ServiceRequestFormValues = {
  categoryId: '',
  provinceId: '',
  cantonId: '',
  addressDetail: '',
  description: '',
};

export const validateServiceRequest = (
  values: ServiceRequestFormValues,
): ServiceRequestFormErrors => {
  const errors: ServiceRequestFormErrors = {};
  const addressDetail = values.addressDetail.trim();
  const description = values.description.trim();

  if (!values.categoryId) {
    errors.categoryId = 'Falta la categoría';
  }
  if (!values.cantonId) {
    errors.cantonId = 'Falta la ubicación';
  }
  if (!addressDetail) {
    errors.addressDetail = 'Falta el detalle de la dirección';
  } else if (addressDetail.length > MAX_ADDRESS_DETAIL_LENGTH) {
    errors.addressDetail = 'El detalle de la dirección no puede tener más de 200 caracteres';
  }
  if (!description) {
    errors.description = 'Falta la descripción';
  } else if (description.length > MAX_DESCRIPTION_LENGTH) {
    errors.description = 'La descripción no puede tener más de 500 caracteres';
  }
  return errors;
};

export const toCreateServiceRequestRequest = (
  values: ServiceRequestFormValues,
): CreateServiceRequestRequest => ({
  categoryId: values.categoryId || null,
  cantonId: values.cantonId || null,
  addressDetail: values.addressDetail.trim(),
  description: values.description.trim(),
});

export const useServiceRequestForm = (categories: ActiveServiceCategory[]) => {
  const [values, setValues] = useState<ServiceRequestFormValues>(EMPTY_VALUES);
  const [errors, setErrors] = useState<ServiceRequestFormErrors>({});

  const category = categories.find((c) => c.id === values.categoryId);
  const selectedRange: FeeRange | null = category
    ? { minFee: category.minFee, maxFee: category.maxFee }
    : null;

  const changeField = (field: ServiceRequestFormField, value: string) => {
    setValues((current) =>
      field === 'provinceId'
        ? { ...current, provinceId: value, cantonId: '' }
        : { ...current, [field]: value },
    );
    setErrors((current) => ({ ...current, [field]: undefined }));
  };

  const validate = (): boolean => {
    const found = validateServiceRequest(values);
    setErrors(found);
    return Object.keys(found).length === 0;
  };

  const reset = () => {
    setValues(EMPTY_VALUES);
    setErrors({});
  };

  return { values, errors, selectedRange, changeField, validate, reset };
};
