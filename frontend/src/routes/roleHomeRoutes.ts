import type { UserRole } from '@/stores/session.types';

export const ROLE_HOME_ROUTES: Record<UserRole, string> = {
  ADMIN: '/admin',
  CLIENT: '/client',
  SERVICE_PROVIDER: '/service-provider',
};
