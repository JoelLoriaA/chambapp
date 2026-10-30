import { doGet } from '@/services/http.service';
import type { SaludResponse } from '@/features/salud/types/salud.types';

export const consultarSalud = (): Promise<SaludResponse> =>
  doGet<SaludResponse>('/api/public/salud');
