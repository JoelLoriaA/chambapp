import { createContext } from 'react';
import type { NotificationsContextValue } from '@/stores/notifications.types';

export const NotificationsContext = createContext<NotificationsContextValue | null>(null);
