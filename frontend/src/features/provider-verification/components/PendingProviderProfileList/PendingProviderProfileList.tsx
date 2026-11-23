import { Link } from 'react-router-dom';
import type { PendingProviderProfile } from '@/features/provider-verification/types/provider-verification.types';
import { formatDate } from '@/utils/formatDate';

interface PendingProviderProfileListProps {
  profiles: PendingProviderProfile[];
}

// The cantons come as "Provincia, Cantón", so they are separated with a semicolon.
export const PendingProviderProfileList = ({ profiles }: PendingProviderProfileListProps) => {
  if (profiles.length === 0) {
    return <p className="muted">No hay perfiles pendientes de verificación.</p>;
  }

  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            <th scope="col">Nombre</th>
            <th scope="col">Identificación</th>
            <th scope="col">Correo</th>
            <th scope="col">Teléfono</th>
            <th scope="col">Categorías</th>
            <th scope="col">Cantones de cobertura</th>
            <th scope="col">Registro</th>
            <th scope="col">Acciones</th>
          </tr>
        </thead>
        <tbody>
          {profiles.map((profile) => (
            <tr key={profile.id}>
              <td data-label="Nombre">
                <strong>{profile.fullName}</strong>
              </td>
              <td data-label="Identificación">{profile.identificationNumber}</td>
              <td data-label="Correo">{profile.email}</td>
              <td data-label="Teléfono">{profile.phone}</td>
              <td data-label="Categorías" className="cell-wrap">
                {profile.categories.join(', ')}
              </td>
              <td data-label="Cantones de cobertura" className="cell-wrap">
                {profile.coverageCantons.join('; ')}
              </td>
              <td data-label="Registro">{formatDate(profile.registeredAt)}</td>
              <td className="cell-actions">
                <Link
                  className="btn btn-primary btn-small"
                  to={`/admin/provider-profiles/${profile.id}`}
                >
                  Revisar
                </Link>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};
