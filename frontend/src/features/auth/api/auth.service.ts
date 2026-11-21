import { doPost } from '@/services/http.service';
import type { LoginRequest, LoginResponse } from '@/features/auth/types/auth.types';

export const signIn = (request: LoginRequest): Promise<LoginResponse> =>
  doPost<LoginResponse>('/api/public/auth/login', request);
