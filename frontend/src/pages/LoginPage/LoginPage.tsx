import { Link, Navigate } from 'react-router-dom';
import { Card } from '@/components/Card/Card';
import { LoginForm, useLogin } from '@/features/auth';
import { ROLE_HOME_ROUTES } from '@/routes/roleHomeRoutes';
import { getErrorMessage } from '@/services/apiError';
import { useSession } from '@/stores/useSession';

export const LoginPage = () => {
  const { session } = useSession();
  const { mutate, isPending, isError, error } = useLogin();

  if (session) {
    return <Navigate to={ROLE_HOME_ROUTES[session.role]} replace />;
  }

  return (
    <main className="page page--narrow">
      <span className="public-brand">
        <span className="material-symbols-rounded" aria-hidden="true">
          handyman
        </span>
        ChambApp
      </span>
      <Card>
        <h1>Iniciar sesión</h1>
        <LoginForm
          onSubmit={(email, password) => mutate({ email, password })}
          isLoading={isPending}
          errorMessage={isError ? getErrorMessage(error) : null}
        />
      </Card>
      <div className="links">
        <p>
          <Link to="/register/service-provider">Registrarme como prestador</Link>
        </p>
        <p>
          <Link to="/register">Crear cuenta de cliente</Link>
        </p>
      </div>
    </main>
  );
};
