import { Link, Navigate, useNavigate } from 'react-router-dom';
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
      <main>
        <h1>Cuenta creada</h1>
        <dl>
          <dt>Nombre completo</dt>
          <dd>{registeredAccount.fullName}</dd>
          <dt>Teléfono</dt>
          <dd>{registeredAccount.phone}</dd>
          <dt>Correo electrónico</dt>
          <dd>{registeredAccount.email}</dd>
        </dl>
        <Link to="/login">Iniciar sesión</Link>
      </main>
    );
  }

  return (
    <main>
      <h1>Crear cuenta de cliente</h1>
      {registration.errorMessage !== null && (
        <p role="alert">{registration.errorMessage}</p>
      )}
      <RegisterForm
        values={values}
        errors={errors}
        isSubmitting={registration.isPending}
        onChange={changeField}
        onSubmit={handleSubmit}
        onCancel={handleCancel}
      />
    </main>
  );
};
