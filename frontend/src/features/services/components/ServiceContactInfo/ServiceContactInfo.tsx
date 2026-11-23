import { Card } from '@/components/Card/Card';
import type {
  ServicePerspective,
  ServiceTracking,
} from '@/features/services/types/services.types';

interface ServiceContactInfoProps {
  perspective: ServicePerspective;
  service: ServiceTracking;
}

// Only what CU-04 releases (FR-017 of CU-04): the other party's e-mail and, for the provider,
// the exact address. Name and phone come with the CU-02 / CU-08 profiles.
export const ServiceContactInfo = ({ perspective, service }: ServiceContactInfoProps) => (
  <Card title="Datos de contacto" icon="contact_mail">
    <dl className="data-list">
      {perspective === 'provider' ? (
        <>
          <dt>Correo del cliente</dt>
          <dd>{service.clientEmail}</dd>
          <dt>Dirección exacta</dt>
          <dd>
            {service.addressDetail}
            <br />
            {service.cantonName}, {service.provinceName}
          </dd>
        </>
      ) : (
        <>
          <dt>Correo del prestador</dt>
          <dd>{service.providerEmail}</dd>
        </>
      )}
    </dl>
  </Card>
);
