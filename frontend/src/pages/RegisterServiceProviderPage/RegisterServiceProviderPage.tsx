import { Link, Navigate, useNavigate } from 'react-router-dom';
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
      <main>
        <h1>Perfil registrado</h1>
        <dl>
          <dt>Nombre completo</dt>
          <dd>{registeredProvider.fullName}</dd>
          <dt>Correo electrónico</dt>
          <dd>{registeredProvider.email}</dd>
          <dt>Cuenta bancaria</dt>
          <dd>terminada en ····{registeredProvider.bankAccountLast4}</dd>
        </dl>
        <p>
          Recibirá solicitudes cuando el Administrador de la Plataforma apruebe su perfil.
        </p>
        <Link to="/login">Iniciar sesión</Link>
      </main>
    );
  }

  if (categories.isPending || provinces.isPending) {
    return (
      <main>
        <h1>Registrarse como prestador</h1>
        <p>Cargando...</p>
      </main>
    );
  }

  if (categories.isError || provinces.isError) {
    return (
      <main>
        <h1>Registrarse como prestador</h1>
        <p role="alert">
          {getErrorMessage(categories.isError ? categories.error : provinces.error)}
        </p>
      </main>
    );
  }

  return (
    <main>
      <h1>Registrarse como prestador</h1>
      {registration.errorMessage !== null && <p role="alert">{registration.errorMessage}</p>}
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
