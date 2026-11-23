import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import {
  PendingProviderProfileList,
  usePendingProviderProfiles,
} from '@/features/provider-verification';
import { getErrorMessage } from '@/services/apiError';

export const PendingProviderProfilesPage = () => {
  const { data, isPending, isError, error } = usePendingProviderProfiles();

  return (
    <main className="page">
      <PageHeader title="Perfiles pendientes de verificación" />
      {isPending && <p className="muted">Consultando los perfiles pendientes...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {data && <PendingProviderProfileList profiles={data} />}
    </main>
  );
};
