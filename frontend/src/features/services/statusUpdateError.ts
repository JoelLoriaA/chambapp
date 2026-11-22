import { getErrorMessage, getErrorResponse } from '@/services/apiError';
import { SERVICE_STATUS_LABELS, type ServiceStatus } from '@/utils/serviceStatus';

const INVALID_SERVICE_STATUS_TRANSITION = 4010;

const isServiceStatus = (value: string | undefined): value is ServiceStatus =>
  value !== undefined && Object.hasOwn(SERVICE_STATUS_LABELS, value);

// FA-01: the backend answers 4010 with the allowed next status in params[0]; the notice names it.
export const describeStatusUpdateError = (error: unknown): string => {
  const response = getErrorResponse(error);
  const allowedNextStatus = response?.params?.[0];
  if (response?.code === INVALID_SERVICE_STATUS_TRANSITION && isServiceStatus(allowedNextStatus)) {
    const nextLabel = SERVICE_STATUS_LABELS[allowedNextStatus];
    return `${response.message}. El siguiente estado permitido es «${nextLabel}».`;
  }
  return getErrorMessage(error);
};
