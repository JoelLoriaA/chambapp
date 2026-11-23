import type { ReactNode } from 'react';
import { Alert } from '@/components/Alert/Alert';
import { Badge } from '@/components/Badge/Badge';
import { Card } from '@/components/Card/Card';
import {
  PROVIDER_PROFILE_STATUS_LABELS,
  PROVIDER_PROFILE_STATUS_TONES,
} from '@/features/provider-verification/providerProfileStatusLabels';
import type { ProviderProfileDetail as ProviderProfileDetailData } from '@/features/provider-verification/types/provider-verification.types';
import { formatDate } from '@/utils/formatDate';

interface ProviderProfileDetailProps {
  profile: ProviderProfileDetailData;
  isSubmitting: boolean;
  errorMessage: string | null;
  onApprove: () => void;
  // The rejection form, shown only while the profile can still be decided.
  children: ReactNode;
}

export const ProviderProfileDetail = ({
  profile,
  isSubmitting,
  errorMessage,
  onApprove,
  children,
}: ProviderProfileDetailProps) => (
  <section className="stack">
    <Card
      title="Datos del prestador"
      icon="badge"
      aside={
        <Badge tone={PROVIDER_PROFILE_STATUS_TONES[profile.status]}>
          {PROVIDER_PROFILE_STATUS_LABELS[profile.status]}
        </Badge>
      }
    >
      <dl className="data-list">
        <dt>Nombre completo</dt>
        <dd>{profile.fullName}</dd>
        <dt>Identificación</dt>
        <dd>{profile.identificationNumber}</dd>
        <dt>Correo</dt>
        <dd>{profile.email}</dd>
        <dt>Teléfono</dt>
        <dd>{profile.phone}</dd>
        <dt>Categorías</dt>
        <dd>{profile.categories.join(', ')}</dd>
        <dt>Cantones de cobertura</dt>
        <dd>{profile.coverageCantons.join('; ')}</dd>
        <dt>Fecha de registro</dt>
        <dd>{formatDate(profile.registeredAt)}</dd>
        {profile.decidedAt !== null && (
          <>
            <dt>Fecha de la decisión</dt>
            <dd>{formatDate(profile.decidedAt)}</dd>
          </>
        )}
        {profile.status === 'REJECTED' && (
          <>
            <dt>Motivo del rechazo</dt>
            <dd>{profile.rejectionReason}</dd>
          </>
        )}
      </dl>
    </Card>

    {profile.status === 'PENDING_VERIFICATION' ? (
      <>
        <Card title="Aprobar perfil" icon="verified_user">
          <div className="stack">
            <p className="muted">
              Al aprobarlo, el perfil queda activo y el prestador empieza a recibir solicitudes de
              sus categorías y cantones.
            </p>
            {errorMessage && <Alert tone="error">{errorMessage}</Alert>}
            <div className="actions">
              <button
                className="btn btn-primary"
                type="button"
                disabled={isSubmitting}
                onClick={onApprove}
              >
                <span className="material-symbols-rounded" aria-hidden="true">
                  check_circle
                </span>
                Aprobar perfil
              </button>
            </div>
          </div>
        </Card>
        {children}
      </>
    ) : (
      <Alert tone="info">Este perfil ya fue verificado y no se puede decidir de nuevo.</Alert>
    )}
  </section>
);
