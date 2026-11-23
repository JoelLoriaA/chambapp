import { useMutation } from '@tanstack/react-query';
import { registrarCuenta } from '@/features/auth/api/auth.service';
import { getErrorMessage } from '@/services/apiError';

export const useRegisterClientAccount = () => {
  const mutation = useMutation({ mutationFn: registrarCuenta });

  return {
    ...mutation,
    errorMessage: mutation.isError ? getErrorMessage(mutation.error) : null,
  };
};
