import { Link } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { Card } from '@/components/Card/Card';
import { HealthStatus, useHealth } from '@/features/health';
import { getErrorMessage } from '@/services/apiError';

export const HomePage = () => {
  const { data, isPending, isError, error } = useHealth();

  return (
    <main className="page page--narrow">
      <div className="public-brand">
        <span className="material-symbols-rounded" aria-hidden="true">
          handyman
        </span>
        <h1>ChambApp</h1>
      </div>
      <Card>
        {isPending && <p className="muted">Consultando el backend...</p>}
        {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
        {data && <HealthStatus health={data} />}
      </Card>
      <Link className="btn btn-primary" to="/login">
        Iniciar sesión
      </Link>
    </main>
  );
};
