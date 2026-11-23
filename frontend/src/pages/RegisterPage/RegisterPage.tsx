import { Link, Navigate, useNavigate } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';
import {
  RegisterForm,
  useRegisterClientAccount,
  useRegisterForm,
  type RegisterClientAccountResponse,
} from '@/features/auth';
import { ROLE_HOME_ROUTES } from '@/routes/roleHomeRoutes';
import { useSession } from '@/stores/useSession';

export const RegisterPage = () => {
  const navigate = useNavigate();
  const { session } = useSession();
  const { values, errors, changeField, validate, reset } = useRegisterForm();
  const registration = useRegisterClientAccount();
  const registeredAccount: RegisterClientAccountResponse | undefined = registration.data;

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

  if (registeredAccount) {
    return (
      <main className="page page--narrow">
        <Card>
          <h1>Cuenta creada</h1>
          <dl className="data-list">
            <dt>Nombre completo</dt>
            <dd>{registeredAccount.fullName}</dd>
            <dt>Teléfono</dt>
            <dd>{registeredAccount.phone}</dd>
            <dt>Correo electrónico</dt>
            <dd>{registeredAccount.email}</dd>
          </dl>
          <Link className="btn btn-primary" to="/login">
            Iniciar sesión
          </Link>
        </Card>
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
      <Card>
        <h1>Crear cuenta de cliente</h1>
        {registration.errorMessage !== null && (
          <Alert tone="error">{registration.errorMessage}</Alert>
        )}
        <RegisterForm
          values={values}
          errors={errors}
          isSubmitting={registration.isPending}
          onChange={changeField}
          onSubmit={handleSubmit}
          onCancel={handleCancel}
        />
      </Card>
    </main>
  );
};
