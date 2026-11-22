import { Navigate, Outlet } from 'react-router-dom';
import { ROLE_HOME_ROUTES } from '@/routes/roleHomeRoutes';
import type { UserRole } from '@/stores/session.types';
import { useSession } from '@/stores/useSession';

interface RequireRoleProps {
  allowedRole: UserRole;
}

export const RequireRole = ({ allowedRole }: RequireRoleProps) => {
  const { session } = useSession();

  if (!session) {
    return <Navigate to="/login" replace />;
  }

  if (session.role !== allowedRole) {
    return <Navigate to={ROLE_HOME_ROUTES[session.role]} replace />;
  }

  return <Outlet />;
};
