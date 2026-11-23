import { Link } from 'react-router-dom';
import { ProviderProfileStatus, useProviderProfile } from '@/features/provider-profile';
import { getErrorResponse } from '@/services/apiError';

// Provider without a profile: the backend answers 400 with this code (PROVIDER_PROFILE_NOT_FOUND).
const PROFILE_NOT_FOUND_CODE = 7004;

export const ServiceProviderHomePage = () => {
  const { data: profile, isPending, isError, error } = useProviderProfile();

  const renderStatus = () => {
    if (isPending) {
      return <p>Cargando...</p>;
    }
    if (isError) {
      const response = getErrorResponse(error);
      return (
        <p role="alert">
          {response?.code === PROFILE_NOT_FOUND_CODE
            ? 'No tiene un perfil de prestador registrado'
            : 'No se pudo cargar el estado del perfil'}
        </p>
      );
    }
    return <ProviderProfileStatus profile={profile} />;
  };

  return (
    <main>
      <h1>Prestador de Servicio</h1>
      {renderStatus()}
      {profile?.status === 'ACTIVE' && (
        <Link to="/service-provider/available-requests">Solicitudes disponibles</Link>
      )}
    </main>
  );
};
