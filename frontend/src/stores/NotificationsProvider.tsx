import { useCallback, useMemo, useRef, useState, type ReactNode } from 'react';
import { NotificationsContext } from '@/stores/NotificationsContext';
import type { Notification } from '@/stores/notifications.types';
import styles from './NotificationsProvider.module.css';

const NOTIFICATION_DURATION_MS = 8000;

interface NotificationsProviderProps {
  children: ReactNode;
}

// In-app notices only (no table, e-mail or push). Each notice closes itself or with its button.
export const NotificationsProvider = ({ children }: NotificationsProviderProps) => {
  const [notifications, setNotifications] = useState<Notification[]>([]);
  const nextId = useRef(0);

  const dismiss = useCallback((id: number) => {
    setNotifications((current) => current.filter((notification) => notification.id !== id));
  }, []);

  const notify = useCallback(
    (message: string) => {
      nextId.current += 1;
      const id = nextId.current;
      setNotifications((current) => [...current, { id, message }]);
      window.setTimeout(() => dismiss(id), NOTIFICATION_DURATION_MS);
    },
    [dismiss],
  );

  const value = useMemo(
    () => ({ notifications, notify, dismiss }),
    [notifications, notify, dismiss],
  );

  return (
    <NotificationsContext.Provider value={value}>
      {children}
      <div className={styles.region} role="status" aria-live="polite">
        {notifications.map((notification) => (
          <div key={notification.id} className={styles.notification}>
            <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
              notifications
            </span>
            <span>{notification.message}</span>
            <button
              className={styles.close}
              type="button"
              aria-label="Cerrar aviso"
              onClick={() => dismiss(notification.id)}
            >
              <span className="material-symbols-rounded" aria-hidden="true">
                close
              </span>
            </button>
          </div>
        ))}
      </div>
    </NotificationsContext.Provider>
  );
};
