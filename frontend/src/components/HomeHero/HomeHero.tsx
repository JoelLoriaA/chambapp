import type { ReactNode } from 'react';
import styles from './HomeHero.module.css';

interface HomeHeroProps {
  // Small label above the greeting (the former title of the page).
  eyebrow?: string;
  greeting: string;
  title: string;
  description: string;
  // Main action of the role, usually a Link styled as the primary button.
  action?: ReactNode;
  // Right column, such as the summary card.
  aside: ReactNode;
}

// Main block of a home page: greeting, title and action on the left; summary on the right.
// One column under 720 px.
export const HomeHero = ({ eyebrow, greeting, title, description, action, aside }: HomeHeroProps) => (
  <section className={styles.hero}>
    <div className={styles.intro}>
      {eyebrow !== undefined && <p className="eyebrow">{eyebrow}</p>}
      <p className={styles.greeting}>{greeting}</p>
      <h1 className={styles.title}>{title}</h1>
      <p className={styles.description}>{description}</p>
      {action !== undefined && <div className={styles.action}>{action}</div>}
    </div>
    <div className={styles.aside}>{aside}</div>
  </section>
);
