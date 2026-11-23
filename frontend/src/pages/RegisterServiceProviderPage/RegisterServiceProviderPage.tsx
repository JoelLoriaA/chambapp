import { Link, Navigate, useNavigate } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';
import {
  ProviderRegistrationForm,
  usePublicProvinces,
  usePublicServiceCategories,
  useRegisterProviderForm,
  useRegisterServiceProvider,
  type RegisterServiceProviderResponse,
} from '@/features/provider-profile';
import { ROLE_HOME_ROUTES } from '@/routes/roleHomeRoutes';
import { getErrorMessage } from '@/services/apiError';
import { useSession } from '@/stores/useSession';

export const RegisterServiceProviderPage = () => {
  const navigate = useNavigate();
  const { session } = useSession();
  const { values, errors, changeField, toggleCategory, toggleCanton, validate, reset } =
    useRegisterProviderForm();
  const registration = useRegisterServiceProvider();
  const categories = usePublicServiceCategories();
  const provinces = usePublicProvinces();
  const registeredProvider: RegisterServiceProviderResponse | undefined = registration.data;

  if (session) {
    return <Navigate to={ROLE_HOME_ROUTES[session.role]} replace />;
  }

  const handleSubmit = () => {
    if (validate()) {
      registration.mutate(values);
    }
  };

  const handleCancel = () => {
    reset();
    navigate('/login');
  };

  if (registeredProvider) {
    return (
      <main className="page page--narrow">
        <Card>
          <h1>Perfil registrado</h1>
          <dl className="data-list">
            <dt>Nombre completo</dt>
            <dd>{registeredProvider.fullName}</dd>
            <dt>Correo electrónico</dt>
            <dd>{registeredProvider.email}</dd>
            <dt>Cuenta bancaria</dt>
            <dd>terminada en ····{registeredProvider.bankAccountLast4}</dd>
          </dl>
          <Alert tone="info">
            Recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil.
          </Alert>
          <Link className="btn btn-primary" to="/login">
            Iniciar sesión
          </Link>
        </Card>
      </main>
    );
  }

  if (categories.isPending || provinces.isPending) {
    return (
      <main className="page page--narrow">
        <h1>Registrarse como prestador</h1>
        <p className="muted">Cargando...</p>
      </main>
    );
  }

  if (categories.isError || provinces.isError) {
    return (
      <main className="page page--narrow">
        <h1>Registrarse como prestador</h1>
        <Alert tone="error">
          {getErrorMessage(categories.isError ? categories.error : provinces.error)}
        </Alert>
      </main>
    );
  }

  return (
    <main className="page page--narrow">
      <span className="public-brand">
        <span className="material-symbols-rounded" aria-hidden="true">
          handyman
        </span>
        ChambApp
      </span>
      <h1>Registrarse como prestador</h1>
      {registration.errorMessage !== null && (
        <Alert tone="error">{registration.errorMessage}</Alert>
      )}
      <ProviderRegistrationForm
        values={values}
        errors={errors}
        categories={categories.data}
        provinces={provinces.data}
        isSubmitting={registration.isPending}
        onChange={changeField}
        onToggleCategory={toggleCategory}
        onToggleCanton={toggleCanton}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
    </main>
  );
};
