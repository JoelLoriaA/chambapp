import { useCallback, useMemo, useState, type ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { SESSION_STORAGE_KEY } from '@/services/http.service';
import { SessionContext } from '@/stores/SessionContext';
import { isUserRole, type SessionUser } from '@/stores/session.types';

interface SessionProviderProps {
  children: ReactNode;
}

const isSessionUser = (value: unknown): value is SessionUser => {
  if (typeof value !== 'object' || value === null) {
    return false;
  }
  const candidate = value as Record<string, unknown>;
  return (
    typeof candidate.id === 'string' &&
    typeof candidate.email === 'string' &&
    typeof candidate.token === 'string' &&
    isUserRole(candidate.role)
  );
};

const readStoredSession = (): SessionUser | null => {
  const stored = localStorage.getItem(SESSION_STORAGE_KEY);
  if (!stored) {
    return null;
  }
  try {
    const parsed: unknown = JSON.parse(stored);
    return isSessionUser(parsed) ? parsed : null;
  } catch {
    return null;
  }
};

export const SessionProvider = ({ children }: SessionProviderProps) => {
  const queryClient = useQueryClient();
  const [session, setSession] = useState<SessionUser | null>(readStoredSession);

  const login = useCallback((user: SessionUser) => {
    localStorage.setItem(SESSION_STORAGE_KEY, JSON.stringify(user));
    setSession(user);
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem(SESSION_STORAGE_KEY);
    queryClient.clear();
    setSession(null);
  }, [queryClient]);

  const value = useMemo(() => ({ session, login, logout }), [session, login, logout]);

  return <SessionContext.Provider value={value}>{children}</SessionContext.Provider>;
};
