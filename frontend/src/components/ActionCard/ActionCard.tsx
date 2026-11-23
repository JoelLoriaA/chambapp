import { Link } from 'react-router-dom';
import styles from './ActionCard.module.css';

interface ActionCardProps {
  to: string;
  icon: string;
  title: string;
  description: string;
  featured?: boolean;
}

// A whole-card link to one action of the role: filled card, text on the left,
// large symbol on the right and the action shown as a pill. The pill is part of the
// link (not a separate button), so the card stays a single focusable element.
export const ActionCard = ({ to, icon, title, description, featured = false }: ActionCardProps) => (
  <Link className={featured ? `${styles.card} ${styles.featured}` : styles.card} to={to}>
    <span className={styles.text}>
      <span className={styles.title}>{title}</span>
      <span className={styles.description}>{description}</span>
      <span className={styles.pill} aria-hidden="true">
        <span className="material-symbols-rounded">arrow_forward</span>
      </span>
    </span>
    <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
      {icon}
    </span>
  </Link>
);
