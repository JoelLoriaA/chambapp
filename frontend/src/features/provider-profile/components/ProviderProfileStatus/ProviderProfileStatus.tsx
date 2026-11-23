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

export const ProviderProfileStatus = ({ profile }: ProviderProfileStatusProps) => (
  <section className={styles.status} data-status={profile.status}>
    <p>{STATUS_MESSAGES[profile.status]}</p>
    {profile.rejectionReason !== null && profile.rejectionReason !== '' && (
      <p>Motivo: {profile.rejectionReason}</p>
    )}
    <p>Cuenta bancaria terminada en {profile.bankAccountLast4}</p>
  </section>
);
