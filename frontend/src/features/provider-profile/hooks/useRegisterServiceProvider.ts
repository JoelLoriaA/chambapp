import { useMutation } from '@tanstack/react-query';
import { registerServiceProvider } from '@/features/provider-profile/api/provider-profile.service';
import { getErrorMessage } from '@/services/apiError';

export const useRegisterServiceProvider = () => {
  const mutation = useMutation({ mutationFn: registerServiceProvider });

  return {
    ...mutation,
    errorMessage: mutation.isError ? getErrorMessage(mutation.error) : null,
  };
};
