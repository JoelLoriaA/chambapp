import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';
import styles from './ServiceProgressBar.module.css';

const PROGRESS_STEPS: ServiceStatus[] = ['CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED'];

const STEP_ICONS: Partial<Record<ServiceStatus, string>> = {
  CONFIRMED: 'handshake',
  ON_THE_WAY: 'local_shipping',
  IN_PROGRESS: 'construction',
  COMPLETED: 'flag',
};

interface ServiceProgressBarProps {
  status: ServiceStatus;
}

// A cancelled service is not in the sequence, so no step is marked.
export const ServiceProgressBar = ({ status }: ServiceProgressBarProps) => {
  const currentIndex = PROGRESS_STEPS.indexOf(status);

  return (
    <ol className={styles.steps} aria-label="Avance del servicio">
      {PROGRESS_STEPS.map((step, index) => {
        const isDone = index < currentIndex;
        const isCurrent = index === currentIndex;
        const stepClass = isDone ? styles.done : isCurrent ? styles.current : '';
        return (
          <li
            key={step}
            className={`${styles.step} ${stepClass}`}
            aria-current={isCurrent ? 'step' : undefined}
          >
            <span className={`material-symbols-rounded ${styles.dot}`} aria-hidden="true">
              {isDone ? 'check' : STEP_ICONS[step]}
            </span>
            <span className={styles.label}>{SERVICE_STATUS_LABELS[step]}</span>
          </li>
        );
      })}
    </ol>
  );
};
