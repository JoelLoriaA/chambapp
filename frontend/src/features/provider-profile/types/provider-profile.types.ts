export interface RegisterServiceProviderRequest {
  fullName: string;
  identificationNumber: string;
  phone: string;
  email: string;
  password: string;
  bankAccountIban: string;
  categoryIds: string[];
  cantonIds: string[];
}

export interface RegisterServiceProviderResponse {
  id: string;
  fullName: string;
  phone: string;
  email: string;
  bankAccountLast4: string;
  status: ProviderProfileStatus;
}

export type ProviderProfileStatus = 'PENDING_VERIFICATION' | 'ACTIVE' | 'REJECTED';

export interface ProviderProfile {
  status: ProviderProfileStatus;
  rejectionReason: string | null;
  bankAccountLast4: string;
}

export interface PublicServiceCategory {
  id: string;
  name: string;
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
