import type { ReactNode } from 'react';
import { ActionCard } from '@/components/ActionCard/ActionCard';
import { Alert } from '@/components/Alert/Alert';
import { HomeHero } from '@/components/HomeHero/HomeHero';
import { SummaryCard } from '@/components/SummaryCard/SummaryCard';
import { useServiceCategories } from '@/features/service-categories';
import { getErrorMessage } from '@/services/apiError';
import { useSession } from '@/stores/useSession';

export const AdminHomePage = () => {
  const { session } = useSession();
  const { data, isPending, isError, error } = useServiceCategories();

  const activeCount = data?.filter((category) => category.active).length ?? 0;
  const stats = [
    { label: 'Activas', value: activeCount },
    { label: 'Inactivas', value: (data?.length ?? 0) - activeCount },
  ];

  let status: ReactNode;
  if (isPending) {
    status = <p className="muted">Consultando las categorías...</p>;
  } else if (isError) {
    status = <Alert tone="error">{getErrorMessage(error)}</Alert>;
  } else if (data.length === 0) {
    status = <p className="muted">No hay categorías de servicio registradas.</p>;
  }

  return (
    <main className="page">
      <HomeHero
        eyebrow="Inicio"
        greeting={`Hola, ${session?.email ?? ''}`}
        title="Administración de ChambApp"
        description="Gestione las categorías de servicio y sus tarifas."
        aside={
          <SummaryCard
            title="Resumen"
            icon="category"
            stats={stats}
            status={status}
          />
        }
      />
      <div className="card-grid">
        <ActionCard
          featured
          to="/admin/service-categories"
          icon="category"
          title="Categorías de servicio"
          description="Cree categorías con su rango de tarifa y comisión, o desactívelas"
        />
        <ActionCard
          to="/admin/provider-profiles"
          icon="verified_user"
          title="Perfiles pendientes de verificación"
          description="Revise los perfiles de prestador y apruébelos o recházelos con un motivo"
        />
      </div>
    </main>
  );
};
