import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';
import styles from './ServiceProgressBar.module.css';

const PROGRESS_STEPS: ServiceStatus[] = ['CONFIRMED', 'ON_THE_WAY', 'IN_PROGRESS', 'COMPLETED'];

interface ServiceProgressBarProps {
  status: ServiceStatus;
}

// A cancelled service is not in the sequence, so no step is marked.
export const ServiceProgressBar = ({ status }: ServiceProgressBarProps) => {
  const currentIndex = PROGRESS_STEPS.indexOf(status);

  return (
    <ol className={styles.steps} aria-label="Avance del servicio">
      {PROGRESS_STEPS.map((step, index) => {
        const stepClass =
          index < currentIndex ? styles.done : index === currentIndex ? styles.current : '';
        return (
          <li
            key={step}
            className={`${styles.step} ${stepClass}`}
            aria-current={index === currentIndex ? 'step' : undefined}
          >
            {SERVICE_STATUS_LABELS[step]}
          </li>
        );
      })}
    </ol>
  );
};
