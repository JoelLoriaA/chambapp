import { HealthStatus, useHealth } from '@/features/health';
import { getErrorMessage } from '@/services/apiError';

export const HomePage = () => {
  const { data, isPending, isError, error } = useHealth();

  if (isPending) {
    return <p>Consultando el backend...</p>;
  }

  if (isError) {
    return <p role="alert">{getErrorMessage(error)}</p>;
  }

  return (
    <main>
      <h1>ChambApp</h1>
      <HealthStatus health={data} />
    </main>
  );
};
