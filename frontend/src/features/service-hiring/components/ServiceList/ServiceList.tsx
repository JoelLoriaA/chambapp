import { Link } from 'react-router-dom';
import { Badge } from '@/components/Badge/Badge';
import type {
  ClientService,
  ProviderService,
} from '@/features/service-hiring/types/service-hiring.types';
import { formatColones } from '@/utils/formatColones';
import { SERVICE_STATUS_LABELS, SERVICE_STATUS_TONES } from '@/utils/serviceStatus';

type ServiceListProps =
  | { perspective: 'client'; services: ClientService[] }
  | { perspective: 'provider'; services: ProviderService[] };

export const ServiceList = (props: ServiceListProps) => {
  const counterpartLabel = props.perspective === 'client' ? 'Prestador' : 'Cliente';

  return (
    <div className="table-wrap">
      <table className="table">
        <thead>
          <tr>
            <th>Número</th>
            <th>Categoría</th>
            <th>Ubicación</th>
            <th>Tarifa</th>
            <th>Estado</th>
            <th>{counterpartLabel}</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          {props.perspective === 'client'
            ? props.services.map((service) => (
                <tr key={service.id}>
                  <td data-label="Número">
                    <strong>{service.requestNumber}</strong>
                  </td>
                  <td data-label="Categoría">{service.categoryName}</td>
                  <td data-label="Ubicación">
                    {service.cantonName}, {service.provinceName}
                  </td>
                  <td data-label="Tarifa" className="amount">
                    {formatColones(service.finalFee)}
                  </td>
                  <td data-label="Estado">
                    <Badge tone={SERVICE_STATUS_TONES[service.status]}>
                      {SERVICE_STATUS_LABELS[service.status]}
                    </Badge>
                  </td>
                  <td data-label={counterpartLabel}>{service.providerEmail}</td>
                  <td className="cell-actions">
                    <Link
                      className="btn btn-secondary btn-small"
                      to={`/client/services/${service.id}/tracking`}
                    >
                      Ver seguimiento
                    </Link>
                  </td>
                </tr>
              ))
            : props.services.map((service) => (
                <tr key={service.id}>
                  <td data-label="Número">
                    <strong>{service.requestNumber}</strong>
                  </td>
                  <td data-label="Categoría">{service.categoryName}</td>
                  <td data-label="Ubicación">
                    {service.cantonName}, {service.provinceName}
                  </td>
                  <td data-label="Tarifa" className="amount">
                    {formatColones(service.finalFee)}
                  </td>
                  <td data-label="Estado">
                    <Badge tone={SERVICE_STATUS_TONES[service.status]}>
                      {SERVICE_STATUS_LABELS[service.status]}
                    </Badge>
                  </td>
                  <td data-label={counterpartLabel}>
                    <span>
                      {service.clientEmail}
                      <br />
                      {service.addressDetail}
                    </span>
                  </td>
                  <td className="cell-actions">
                    <Link
                      className="btn btn-secondary btn-small"
                      to={`/service-provider/services/${service.id}/tracking`}
                    >
                      Ver seguimiento
                    </Link>
                  </td>
                </tr>
              ))}
        </tbody>
      </table>
    </div>
  );
};
