export const USER_ROLES = ['CLIENT', 'SERVICE_PROVIDER', 'ADMIN'] as const;

export type UserRole = (typeof USER_ROLES)[number];

export const isUserRole = (value: unknown): value is UserRole =>
  typeof value === 'string' && (USER_ROLES as readonly string[]).includes(value);

export interface SessionUser {
  id: string;
  email: string;
  role: UserRole;
  token: string;
}

export interface SessionContextValue {
  session: SessionUser | null;
  login: (user: SessionUser) => void;
  logout: () => void;
}
