import type { ReactNode } from 'react';
import { Card } from '@/components/Card/Card';
import styles from './SummaryCard.module.css';

export interface SummaryStat {
  label: string;
  value: number;
}

export interface SummaryItem {
  id: string;
  title: string;
  detail: string;
  badge?: ReactNode;
}

interface SummaryCardProps {
  title: string;
  icon?: string;
  stats?: SummaryStat[];
  itemsTitle?: string;
  items?: SummaryItem[];
  // Loading, error or empty state; shown instead of the data when present.
  status?: ReactNode;
}

// Presentation only and informative: no links or buttons. The home page that uses it gets the
// data with the hooks of its features.
export const SummaryCard = ({
  title,
  icon,
  stats,
  itemsTitle,
  items,
  status,
}: SummaryCardProps) => (
  <Card title={title} icon={icon}>
    {status ?? (
      <>
        {stats !== undefined && stats.length > 0 && (
          <dl className={styles.stats}>
            {stats.map((stat) => (
              <div key={stat.label} className={styles.stat}>
                <dt className={styles.statLabel}>{stat.label}</dt>
                <dd className={styles.statValue}>{stat.value}</dd>
              </div>
            ))}
          </dl>
        )}
        {items !== undefined && items.length > 0 && (
          <div className={styles.recent}>
            {itemsTitle !== undefined && <h3 className="eyebrow">{itemsTitle}</h3>}
            <ul className={styles.list}>
              {items.map((item) => (
                <li key={item.id} className={styles.item}>
                  <span className={styles.itemText}>
                    <strong>{item.title}</strong>
                    <span className={styles.itemDetail}>{item.detail}</span>
                  </span>
                  {item.badge}
                </li>
              ))}
            </ul>
          </div>
        )}
      </>
    )}
  </Card>
);
