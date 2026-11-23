import type { ProviderProfile } from '@/features/provider-profile/types/provider-profile.types';
import styles from './ProviderProfileStatus.module.css';

interface ProviderProfileStatusProps {
  profile: ProviderProfile;
}

const STATUS_MESSAGES: Record<ProviderProfile['status'], string> = {
  PENDING_VERIFICATION:
    'Su perfil está pendiente de verificación. Recibirá solicitudes cuando el Administrador de la Plataforma lo apruebe.',
  ACTIVE: 'Su perfil está activo.',
  REJECTED: 'Su perfil fue rechazado.',
};

const STATUS_ICONS: Record<ProviderProfile['status'], string> = {
  PENDING_VERIFICATION: 'hourglass_top',
  ACTIVE: 'verified',
  REJECTED: 'block',
};

export const ProviderProfileStatus = ({ profile }: ProviderProfileStatusProps) => (
  <section className={styles.status} data-status={profile.status}>
    <span className={`material-symbols-rounded ${styles.icon}`} aria-hidden="true">
      {STATUS_ICONS[profile.status]}
    </span>
    <div className={styles.body}>
      <p className={styles.message}>{STATUS_MESSAGES[profile.status]}</p>
      {profile.rejectionReason !== null && profile.rejectionReason !== '' && (
        <p>Motivo: {profile.rejectionReason}</p>
      )}
      <p className={styles.bank}>
        <span className="material-symbols-rounded" aria-hidden="true">
          account_balance
        </span>
        Cuenta bancaria terminada en {profile.bankAccountLast4}
      </p>
    </div>
  </section>
);
