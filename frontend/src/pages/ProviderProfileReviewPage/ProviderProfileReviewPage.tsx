import { useState } from 'react';
import { useNavigate, useParams } from 'react-router-dom';
import { Alert } from '@/components/Alert/Alert';
import { PageHeader } from '@/components/PageHeader/PageHeader';
import {
  ProviderProfileDetail,
  RejectionForm,
  useApproveProviderProfile,
  useProviderProfileDetail,
  useRejectProviderProfile,
} from '@/features/provider-verification';
import { getErrorMessage } from '@/services/apiError';
import { useNotifications } from '@/stores/useNotifications';

const PENDING_PROFILES_PATH = '/admin/provider-profiles';

export const ProviderProfileReviewPage = () => {
  const { id = '' } = useParams<{ id: string }>();
  const navigate = useNavigate();
  const { notify } = useNotifications();
  const [reason, setReason] = useState('');
  const { data, isPending, isError, error } = useProviderProfileDetail(id);
  const approveProfile = useApproveProviderProfile(id);
  const rejectProfile = useRejectProviderProfile(id);

  const isSubmitting = approveProfile.isPending || rejectProfile.isPending;

  const handleApprove = () => {
    if (!data) {
      return;
    }
    const message =
      `¿Desea aprobar el perfil de ${data.fullName}? ` +
      'Quedará activo y empezará a recibir solicitudes.';
    if (!window.confirm(message)) {
      return;
    }
    rejectProfile.reset();
    approveProfile.mutate(undefined, {
      onSuccess: (profile) => {
        notify(`El perfil de ${profile.fullName} fue aprobado y quedó activo.`);
        navigate(PENDING_PROFILES_PATH);
      },
    });
  };

  // The reason goes as typed: the backend trims it and answers FA-02 and the length limit.
  const handleReject = () => {
    approveProfile.reset();
    rejectProfile.mutate(
      { reason },
      {
        onSuccess: (profile) => {
          notify(`El perfil de ${profile.fullName} fue rechazado.`);
          navigate(PENDING_PROFILES_PATH);
        },
      },
    );
  };

  const handleCancelRejection = () => {
    setReason('');
    rejectProfile.reset();
  };

  return (
    <main className="page">
      <PageHeader
        title="Revisión del perfil"
        backTo={PENDING_PROFILES_PATH}
        backLabel="Volver a los perfiles pendientes"
      />
      {isPending && <p className="muted">Consultando el perfil...</p>}
      {isError && <Alert tone="error">{getErrorMessage(error)}</Alert>}
      {data && (
        <ProviderProfileDetail
          profile={data}
          isSubmitting={isSubmitting}
          errorMessage={approveProfile.isError ? getErrorMessage(approveProfile.error) : null}
          onApprove={handleApprove}
        >
          <RejectionForm
            reason={reason}
            error={rejectProfile.isError ? getErrorMessage(rejectProfile.error) : null}
            isSubmitting={isSubmitting}
            onChange={setReason}
            onCancel={handleCancelRejection}
            onSubmit={handleReject}
          />
        </ProviderProfileDetail>
      )}
    </main>
  );
};
