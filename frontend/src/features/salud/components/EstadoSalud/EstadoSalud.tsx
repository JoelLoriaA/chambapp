import type { SaludResponse } from '@/features/salud/types/salud.types';
import styles from './EstadoSalud.module.css';

interface EstadoSaludProps {
  salud: SaludResponse;
}

export const EstadoSalud = ({ salud }: EstadoSaludProps) => (
  <dl className={styles.estado}>
    <dt>Estado del backend</dt>
    <dd>{salud.estado}</dd>
    <dt>Categorías activas</dt>
    <dd>{salud.categoriasActivas}</dd>
    <dt>Fecha de la respuesta</dt>
    <dd>{new Date(salud.fecha).toLocaleString('es-CR')}</dd>
  </dl>
);
