import type {
  ServicePerspective,
  ServiceTracking,
} from '@/features/services/types/services.types';
import styles from './ServiceContactInfo.module.css';

interface ServiceContactInfoProps {
  perspective: ServicePerspective;
  service: ServiceTracking;
}

// Only what CU-04 releases (FR-017 of CU-04): the other party's e-mail and, for the provider,
// the exact address. Name and phone come with the CU-02 / CU-08 profiles.
export const ServiceContactInfo = ({ perspective, service }: ServiceContactInfoProps) => (
  <section>
    <h2>Datos de contacto</h2>
    <dl className={styles.contact}>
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
  </section>
);
