import styles from './HowItWorks.module.css';

export interface HowItWorksStep {
  icon: string;
  text: string;
}

interface HowItWorksProps {
  title: string;
  steps: HowItWorksStep[];
}

// Numbered steps of a role: in a row on wide screens, in a column on narrow ones.
export const HowItWorks = ({ title, steps }: HowItWorksProps) => (
  <section className={styles.section}>
    <h2>{title}</h2>
    <ol className={styles.steps}>
      {steps.map((step, index) => (
        <li key={step.text} className={styles.step}>
          <span className={styles.top}>
            <span className={styles.number} aria-hidden="true">
              {index + 1}
            </span>
            <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
              {step.icon}
            </span>
          </span>
          <span className={styles.text}>{step.text}</span>
        </li>
      ))}
    </ol>
  </section>
);
