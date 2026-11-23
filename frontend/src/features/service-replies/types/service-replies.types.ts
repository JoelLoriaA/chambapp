export interface AvailableServiceRequest {
  id: string;
  requestNumber: string;
  categoryName: string;
  provinceName: string;
  cantonName: string;
  description: string;
  minFee: number;
  maxFee: number;
  createdAt: string;
}

export interface ProviderReply {
  id: string;
  requestId: string;
  proposedFee: number;
  status: string;
  createdAt: string;
}

export interface AvailableServiceRequestDetail {
  request: AvailableServiceRequest;
  reply: ProviderReply | null;
}

export interface ReplyToRequestRequest {
  proposedFee: number | null;
}
