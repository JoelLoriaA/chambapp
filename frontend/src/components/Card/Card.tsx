import type { ReactNode } from 'react';
import styles from './Card.module.css';

// outlined: soft border, for forms, tables and summaries. filled: field background, no border.
export type CardVariant = 'outlined' | 'filled';

interface CardProps {
  title?: string;
  icon?: string;
  // Content on the right of the title, such as a status badge.
  aside?: ReactNode;
  highlighted?: boolean;
  variant?: CardVariant;
  children: ReactNode;
}

export const Card = ({
  title,
  icon,
  aside,
  highlighted = false,
  variant = 'outlined',
  children,
}: CardProps) => {
  const classNames = [styles.card, styles[variant], highlighted ? styles.highlighted : '']
    .filter(Boolean)
    .join(' ');

  return (
    <section className={classNames}>
      {(title !== undefined || aside !== undefined) && (
        <header className={styles.header}>
          {title !== undefined && (
            <h2 className={styles.title}>
              {icon !== undefined && (
                <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
                  {icon}
                </span>
              )}
              {title}
            </h2>
          )}
          {aside}
        </header>
      )}
      {children}
    </section>
  );
};
