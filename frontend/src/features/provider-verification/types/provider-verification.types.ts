export type ProviderProfileStatus = 'PENDING_VERIFICATION' | 'ACTIVE' | 'REJECTED';

// Mirror of PendingProviderProfileResponse. identificationNumber already comes formatted
// (0-0000-0000) and coverageCantons as "Provincia, Cantón", both sorted by the backend.
export interface PendingProviderProfile {
  id: string;
  fullName: string;
  identificationNumber: string;
  email: string;
  phone: string;
  categories: string[];
  coverageCantons: string[];
  registeredAt: string;
}

// Mirror of ProviderProfileDetailResponse, also returned by the approval and the rejection.
export interface ProviderProfileDetail extends PendingProviderProfile {
  status: ProviderProfileStatus;
  rejectionReason: string | null;
  decidedAt: string | null;
}

export interface RejectProviderProfileRequest {
  reason: string | null;
}
