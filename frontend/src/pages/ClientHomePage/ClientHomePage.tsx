import type { ReactNode } from 'react';
import { ActionCard } from '@/components/ActionCard/ActionCard';
import { Alert } from '@/components/Alert/Alert';
import { Badge } from '@/components/Badge/Badge';
import { HomeHero } from '@/components/HomeHero/HomeHero';
import { HowItWorks } from '@/components/HowItWorks/HowItWorks';
import { SummaryCard } from '@/components/SummaryCard/SummaryCard';
import {
  REQUEST_STATUS_LABELS,
  REQUEST_STATUS_TONES,
  useClientServiceRequests,
  type RequestStatus,
} from '@/features/service-requests';
import { getErrorMessage } from '@/services/apiError';
import { useSession } from '@/stores/useSession';

const SUMMARY_STATUSES: RequestStatus[] = ['PENDING', 'HIRED', 'CANCELLED'];
const RECENT_COUNT = 3;

const STEPS = [
  { icon: 'edit_note', text: 'Publique su solicitud' },
  { icon: 'forum', text: 'Reciba respuestas de prestadores' },
  { icon: 'task_alt', text: 'Contrate y dé seguimiento al servicio' },
];

export const ClientHomePage = () => {
  const { session } = useSession();
  const { data, isPending, isError, error } = useClientServiceRequests();

  // Derived in the render: counts per status and the most recent requests.
  const stats = SUMMARY_STATUSES.map((status) => ({
    label: REQUEST_STATUS_LABELS[status],
    value: data?.filter((request) => request.status === status).length ?? 0,
  }));
  const recent = [...(data ?? [])]
    .sort((a, b) => b.createdAt.localeCompare(a.createdAt))
    .slice(0, RECENT_COUNT)
    .map((request) => ({
      id: request.id,
      title: request.requestNumber,
      detail: request.categoryName,
      badge: (
        <Badge tone={REQUEST_STATUS_TONES[request.status]}>
          {REQUEST_STATUS_LABELS[request.status]}
        </Badge>
      ),
    }));

  let status: ReactNode;
  if (isPending) {
    status = <p className="muted">Consultando sus solicitudes...</p>;
  } else if (isError) {
    status = <Alert tone="error">{getErrorMessage(error)}</Alert>;
  } else if (data.length === 0) {
    status = <p className="muted">Todavía no ha publicado solicitudes.</p>;
  }

  return (
    <main className="page">
      <HomeHero
        eyebrow="Inicio"
        greeting={`Hola, ${session?.email ?? ''}`}
        title="¿Qué trabajo necesita resolver hoy?"
        description="Publique su solicitud y reciba propuestas de prestadores de su zona."
        aside={
          <SummaryCard
            title="Resumen"
            icon="receipt_long"
            stats={stats}
            itemsTitle="Más recientes"
            items={recent}
            status={status}
          />
        }
      />
      <div className="card-grid">
        <ActionCard
          featured
          to="/client/service-requests/new"
          icon="bolt"
          title="Publicar solicitud"
          description="Describa el trabajo y reciba propuestas de prestadores"
        />
        <ActionCard
          to="/client/service-requests"
          icon="receipt_long"
          title="Mis solicitudes"
          description="Revise sus solicitudes y las respuestas de los prestadores"
        />
        <ActionCard
          to="/client/services"
          icon="handshake"
          title="Mis servicios"
          description="Siga el estado de los servicios contratados"
        />
      </div>
      <HowItWorks title="Cómo funciona" steps={STEPS} />
    </main>
  );
};
