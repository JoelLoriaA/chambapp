import { doGet } from '@/services/http.service';
import type { HealthResponse } from '@/features/health/types/health.types';

export const getHealth = (): Promise<HealthResponse> =>
  doGet<HealthResponse>('/api/public/health');
