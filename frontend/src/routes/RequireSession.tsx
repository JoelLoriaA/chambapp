import { Navigate, Outlet } from 'react-router-dom';
import { useSession } from '@/stores/useSession';

export const RequireSession = () => {
  const { session } = useSession();

  if (!session) {
    return <Navigate to="/login" replace />;
  }

  return <Outlet />;
};
