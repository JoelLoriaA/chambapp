import { EstadoSalud, useSalud } from '@/features/salud';
import { obtenerMensajeDeError } from '@/services/apiError';

export const InicioPage = () => {
  const { data, isPending, isError, error } = useSalud();

  if (isPending) {
    return <p>Consultando el backend...</p>;
  }

  if (isError) {
    return <p role="alert">{obtenerMensajeDeError(error)}</p>;
  }

  return (
    <main>
      <h1>ChambApp</h1>
      <EstadoSalud salud={data} />
    </main>
  );
};
