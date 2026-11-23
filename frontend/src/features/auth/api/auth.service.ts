import { doPost } from '@/services/http.service';
import type {
  LoginRequest,
  LoginResponse,
  RegisterClientAccountRequest,
  RegisterClientAccountResponse,
} from '@/features/auth/types/auth.types';

export const signIn = (request: LoginRequest): Promise<LoginResponse> =>
  doPost<LoginResponse>('/api/public/auth/login', request);

export const registrarCuenta = (
  request: RegisterClientAccountRequest,
): Promise<RegisterClientAccountResponse> =>
  doPost<RegisterClientAccountResponse>('/api/public/auth/register', request);
