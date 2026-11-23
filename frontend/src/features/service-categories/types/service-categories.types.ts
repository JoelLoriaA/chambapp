export interface ServiceCategoryResponse {
  id: string;
  name: string;
  minFee: number;
  maxFee: number;
  commissionPercentage: number;
  active: boolean;
  pendingRequestCount: number;
}

export interface CreateServiceCategoryRequest {
  name: string;
  minFee: number | null;
  maxFee: number | null;
  commissionPercentage: number | null;
}

// What the Administrator types: numeric fields stay as text until the request is built.
export interface ServiceCategoryFormValues {
  name: string;
  minFee: string;
  maxFee: string;
  commissionPercentage: string;
}

export type ServiceCategoryField = keyof ServiceCategoryFormValues;

export type ServiceCategoryFormErrors = Partial<Record<ServiceCategoryField, string>>;
