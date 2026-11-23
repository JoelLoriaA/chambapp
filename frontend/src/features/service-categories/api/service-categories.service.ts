import { doGet, doPatch, doPost } from '@/services/http.service';
import type {
  CreateServiceCategoryRequest,
  ServiceCategoryResponse,
} from '@/features/service-categories/types/service-categories.types';

const SERVICE_CATEGORIES_URL = '/api/private/admin/service-categories';

export const getServiceCategories = (): Promise<ServiceCategoryResponse[]> =>
  doGet<ServiceCategoryResponse[]>(SERVICE_CATEGORIES_URL);

export const createServiceCategory = (
  request: CreateServiceCategoryRequest,
): Promise<ServiceCategoryResponse> =>
  doPost<ServiceCategoryResponse>(SERVICE_CATEGORIES_URL, request);

export const deactivateServiceCategory = (id: string): Promise<ServiceCategoryResponse> =>
  doPatch<ServiceCategoryResponse>(`${SERVICE_CATEGORIES_URL}/${id}/deactivate`);
