import type { ReactNode } from 'react';
import styles from './Badge.module.css';

export type BadgeTone = 'neutral' | 'warning' | 'info' | 'success' | 'danger';

interface BadgeProps {
  tone: BadgeTone;
  children: ReactNode;
}

export const Badge = ({ tone, children }: BadgeProps) => (
  <span className={`${styles.badge} ${styles[tone]}`}>
    <span className={styles.dot} aria-hidden="true" />
    {children}
  </span>
);
