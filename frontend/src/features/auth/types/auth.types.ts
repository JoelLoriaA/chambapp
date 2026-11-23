export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
}

export interface RegisterClientAccountRequest {
  fullName: string;
  phone: string;
  email: string;
  password: string;
}

export interface RegisterClientAccountResponse {
  id: string;
  fullName: string;
  phone: string;
  email: string;
}
