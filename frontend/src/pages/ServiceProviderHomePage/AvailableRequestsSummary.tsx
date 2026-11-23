import type { ReactNode } from 'react';
import { Alert } from '@/components/Alert/Alert';
import { SummaryCard } from '@/components/SummaryCard/SummaryCard';
import { getReplyErrorMessage, useAvailableServiceRequests } from '@/features/service-replies';

const RECENT_COUNT = 3;

// Container of the provider summary. ServiceProviderHomePage mounts it only with an active
// profile, so a pending or rejected provider never asks for available requests (CU-09, FA-04).
export const AvailableRequestsSummary = () => {
  const { data, isPending, isError, error } = useAvailableServiceRequests();

  const recent = [...(data ?? [])]
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
    .slice(0, RECENT_COUNT)
    .map((request) => ({
      id: request.id,
      title: request.requestNumber,
      detail: `${request.categoryName} · ${request.provinceName}, ${request.cantonName}`,
    }));

  let status: ReactNode;
  if (isPending) {
    status = <p className="muted">Consultando las solicitudes...</p>;
  } else if (isError) {
    status = <Alert tone="error">{getReplyErrorMessage(error)}</Alert>;
  } else if (data.length === 0) {
    status = <p className="muted">No hay solicitudes disponibles por el momento</p>;
  }

  return (
    <SummaryCard
      title="Resumen"
      icon="work"
      stats={[{ label: 'Solicitudes disponibles', value: data?.length ?? 0 }]}
      itemsTitle="Más recientes"
      items={recent}
      status={status}
    />
  );
};
