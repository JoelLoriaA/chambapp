// Single shared type: used by both the client and the provider views of a service.
export type ServiceStatus = 'CONFIRMED';

export interface ServiceRequestReply {
  id: string;
  providerEmail: string;
  proposedFee: number;
  createdAt: string;
}

export interface ServiceRequestReplies {
  requestStatus: string;
  minFee: number;
  maxFee: number;
  replies: ServiceRequestReply[];
}

export interface HireProviderRequest {
  replyId: string;
}

export interface ClientService {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  providerEmail: string;
  finalFee: number;
  status: ServiceStatus;
  createdAt: string;
}

export interface ProviderService {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  addressDetail: string;
  description: string;
  clientEmail: string;
  finalFee: number;
  status: ServiceStatus;
  createdAt: string;
}

export type HireProviderResponse = ClientService;
