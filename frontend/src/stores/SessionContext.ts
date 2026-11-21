import { createContext } from 'react';
import type { SessionContextValue } from '@/stores/session.types';

export const SessionContext = createContext<SessionContextValue | null>(null);
