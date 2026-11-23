import type { ReactNode } from 'react';
import styles from './Alert.module.css';

export type AlertTone = 'error' | 'success' | 'info' | 'warning';

const ALERT_ICONS: Record<AlertTone, string> = {
  error: 'error',
  success: 'check_circle',
  info: 'info',
  warning: 'warning',
};

interface AlertProps {
  tone: AlertTone;
  children: ReactNode;
}

// Errors are announced right away (role="alert"); the other tones politely (role="status").
export const Alert = ({ tone, children }: AlertProps) => (
  <div className={`${styles.alert} ${styles[tone]}`} role={tone === 'error' ? 'alert' : 'status'}>
    <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
      {ALERT_ICONS[tone]}
    </span>
    <div className={styles.content}>{children}</div>
  </div>
);
