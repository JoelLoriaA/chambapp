import { Link } from 'react-router-dom';
import type {
  ClientService,
  ProviderService,
} from '@/features/service-hiring/types/service-hiring.types';
import { formatColones } from '@/utils/formatColones';
import { SERVICE_STATUS_LABELS } from '@/utils/serviceStatus';
import styles from './ServiceList.module.css';

type ServiceListProps =
  | { perspective: 'client'; services: ClientService[] }
  | { perspective: 'provider'; services: ProviderService[] };

export const ServiceList = (props: ServiceListProps) => (
  <table className={styles.table}>
    <thead>
      <tr>
        <th>Número</th>
        <th>Categoría</th>
        <th>Ubicación</th>
        <th>Tarifa</th>
        <th>Estado</th>
        <th>{props.perspective === 'client' ? 'Prestador' : 'Cliente'}</th>
        <th>Acciones</th>
      </tr>
    </thead>
    <tbody>
      {props.perspective === 'client'
        ? props.services.map((service) => (
            <tr key={service.id}>
              <td>{service.requestNumber}</td>
              <td>{service.categoryName}</td>
              <td>
                {service.cantonName}, {service.provinceName}
              </td>
              <td>{formatColones(service.finalFee)}</td>
              <td>{SERVICE_STATUS_LABELS[service.status]}</td>
              <td>{service.providerEmail}</td>
              <td>
                <Link to={`/client/services/${service.id}/tracking`}>Ver seguimiento</Link>
              </td>
            </tr>
          ))
        : props.services.map((service) => (
            <tr key={service.id}>
              <td>{service.requestNumber}</td>
              <td>{service.categoryName}</td>
              <td>
                {service.cantonName}, {service.provinceName}
              </td>
              <td>{formatColones(service.finalFee)}</td>
              <td>{SERVICE_STATUS_LABELS[service.status]}</td>
              <td>
                {service.clientEmail}
                <br />
                {service.addressDetail}
              </td>
              <td>
                <Link to={`/service-provider/services/${service.id}/tracking`}>Ver seguimiento</Link>
              </td>
            </tr>
          ))}
    </tbody>
  </table>
);
