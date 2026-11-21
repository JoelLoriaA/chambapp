import { Link } from 'react-router-dom';
import { HealthStatus, useHealth } from '@/features/health';
import { getErrorMessage } from '@/services/apiError';

export const HomePage = () => {
  const { data, isPending, isError, error } = useHealth();

  return (
    <main>
      <h1>ChambApp</h1>
      {isPending && <p>Consultando el backend...</p>}
      {isError && <p role="alert">{getErrorMessage(error)}</p>}
      {data && <HealthStatus health={data} />}
      <Link to="/login">Iniciar sesión</Link>
    </main>
  );
};
