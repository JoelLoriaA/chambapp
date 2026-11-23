import type { BadgeTone } from '@/components/Badge/Badge';
import type { ProviderProfileStatus } from '@/features/provider-verification/types/provider-verification.types';

export const PROVIDER_PROFILE_STATUS_LABELS: Record<ProviderProfileStatus, string> = {
  PENDING_VERIFICATION: 'Pendiente de verificación',
  ACTIVE: 'Activo',
  REJECTED: 'Rechazado',
};

// Color of the profile status badge.
export const PROVIDER_PROFILE_STATUS_TONES: Record<ProviderProfileStatus, BadgeTone> = {
  PENDING_VERIFICATION: 'warning',
  ACTIVE: 'success',
  REJECTED: 'danger',
};
