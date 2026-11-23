import type { ReactNode } from 'react';
import { Link } from 'react-router-dom';
import styles from './PageHeader.module.css';

interface PageHeaderProps {
  title: string;
  backTo?: string;
  backLabel?: string;
  // Main action of the page, shown on the right of the title.
  action?: ReactNode;
}

export const PageHeader = ({ title, backTo, backLabel, action }: PageHeaderProps) => (
  <div className={styles.header}>
    {backTo !== undefined && backLabel !== undefined && (
      <Link className={styles.back} to={backTo}>
        <span className={`material-symbols-rounded ${styles.backIcon}`} aria-hidden="true">
          arrow_back
        </span>
        {backLabel}
      </Link>
    )}
    <div className={styles.row}>
      <h1>{title}</h1>
      {action}
    </div>
  </div>
);
