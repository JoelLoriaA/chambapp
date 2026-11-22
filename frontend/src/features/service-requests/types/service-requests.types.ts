export type RequestStatus = 'PENDING' | 'CANCELLED' | 'HIRED';

export interface ActiveServiceCategory {
  id: string;
  name: string;
  minFee: number;
  maxFee: number;
}

export interface Canton {
  id: string;
  name: string;
}

export interface Province {
  id: string;
  name: string;
  cantons: Canton[];
}

export interface CreateServiceRequestRequest {
  categoryId: string | null;
  cantonId: string | null;
  addressDetail: string;
  description: string;
}

export interface ServiceRequestResponse {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  addressDetail: string;
  description: string;
  status: RequestStatus;
  minFee: number;
  maxFee: number;
  createdAt: string;
}

export interface ServiceRequestFormValues {
  categoryId: string;
  provinceId: string;
  cantonId: string;
  addressDetail: string;
  description: string;
}

export type ServiceRequestFormField = keyof ServiceRequestFormValues;

export type ServiceRequestFormErrors = Partial<Record<ServiceRequestFormField, string>>;

export interface FeeRange {
  minFee: number;
  maxFee: number;
}
