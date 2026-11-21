import { useContext } from 'react';
import { SessionContext } from '@/stores/SessionContext';

export const useSession = () => {
  const ctx = useContext(SessionContext);
  if (!ctx) {
    throw new Error('useSession must be used inside SessionProvider');
  }
  return ctx;
};
