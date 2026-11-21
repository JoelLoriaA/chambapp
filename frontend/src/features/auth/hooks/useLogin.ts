import { useMutation } from '@tanstack/react-query';
import { useNavigate } from 'react-router-dom';
import { signIn } from '@/features/auth/api/auth.service';
import type { LoginRequest } from '@/features/auth/types/auth.types';
import { ROLE_HOME_ROUTES } from '@/routes/roleHomeRoutes';
import { isUserRole, type SessionUser } from '@/stores/session.types';
import { useSession } from '@/stores/useSession';
import { decodeJwtPayload } from '@/utils/decodeJwtPayload';

const toSessionUser = (token: string): SessionUser => {
  const payload = decodeJwtPayload(token);
  if (typeof payload !== 'object' || payload === null) {
    throw new Error('Invalid token payload');
  }
  const claims = payload as Record<string, unknown>;
  if (
    typeof claims.id !== 'string' ||
    typeof claims.username !== 'string' ||
    !isUserRole(claims.roles)
  ) {
    throw new Error('Invalid token claims');
  }
  return { id: claims.id, email: claims.username, role: claims.roles, token };
};

const signInAndBuildSession = async (request: LoginRequest): Promise<SessionUser> => {
  const { token } = await signIn(request);
  return toSessionUser(token);
};

export const useLogin = () => {
  const { login } = useSession();
  const navigate = useNavigate();

  return useMutation({
    mutationFn: signInAndBuildSession,
    onSuccess: (user) => {
      login(user);
      navigate(ROLE_HOME_ROUTES[user.role], { replace: true });
    },
  });
};
