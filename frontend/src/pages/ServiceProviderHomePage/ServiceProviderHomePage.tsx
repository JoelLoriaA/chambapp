import { Link } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { HomeHero } from '@/components/HomeHero/HomeHero';
import { HowItWorks } from '@/components/HowItWorks/HowItWorks';
import { SummaryCard } from '@/components/SummaryCard/SummaryCard';
import { ProviderProfileStatus, useProviderProfile } from '@/features/provider-profile';
import { getErrorResponse } from '@/services/apiError';
import { useSession } from '@/stores/useSession';
import { AvailableRequestsSummary } from '@/pages/ServiceProviderHomePage/AvailableRequestsSummary';

// Provider without a profile: the backend answers 400 with this code (PROVIDER_PROFILE_NOT_FOUND).
const PROFILE_NOT_FOUND_CODE = 7004;

const STEPS = [
  { icon: 'search', text: 'Revise las solicitudes disponibles' },
  { icon: 'send', text: 'Envíe su propuesta' },
  { icon: 'handyman', text: 'Atienda el servicio contratado' },
];

export const ServiceProviderHomePage = () => {
  const { session } = useSession();
  const { data: profile, isPending, isError, error } = useProviderProfile();
  const isActive = profile?.status === 'ACTIVE';

  const renderStatus = () => {
    if (isPending) {
      return <p className="muted">Cargando...</p>;
    }
    if (isError) {
      const response = getErrorResponse(error);
      return (
        <Alert tone="error">
          {response?.code === PROFILE_NOT_FOUND_CODE
            ? 'No tiene un perfil de prestador registrado'
            : 'No se pudo cargar el estado del perfil'}
        </Alert>
      );
    }
    return <ProviderProfileStatus profile={profile} />;
  };

  // Only an active profile sees available requests (CU-09, FA-04); otherwise the summary waits.
  const renderSummary = () => {
    if (isActive) {
      return <AvailableRequestsSummary />;
    }
    return (
      <SummaryCard
        title="Resumen"
        icon="work"
        status={
          <p className="muted">
            {isPending
              ? 'Cargando...'
              : 'Las solicitudes disponibles se muestran cuando su perfil está activo.'}
          </p>
        }
      />
    );
  };

  return (
    <main className="page">
      <HomeHero
        eyebrow="Prestador de Servicio"
        greeting={`Hola, ${session?.email ?? ''}`}
        title="Encuentre su próximo trabajo"
        description="Revise las solicitudes disponibles y envíe su propuesta."
        action={
          isActive ? (
            <Link className="btn btn-primary" to="/service-provider/available-requests">
              <span className="material-symbols-rounded" aria-hidden="true">
                work
              </span>
              Solicitudes disponibles
            </Link>
          ) : undefined
        }
        aside={renderSummary()}
      />
      {renderStatus()}
      <HowItWorks title="Cómo funciona" steps={STEPS} />
    </main>
  );
};
