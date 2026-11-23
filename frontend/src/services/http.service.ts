import axios from 'axios';

const baseURL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export const SESSION_STORAGE_KEY = 'chambapp_session';

const PRIVATE_API_PREFIX = '/api/private/';

export const http = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
});

const readStoredToken = (): string | null => {
  const stored = localStorage.getItem(SESSION_STORAGE_KEY);
  if (!stored) {
    return null;
  }
  try {
    const parsed: unknown = JSON.parse(stored);
    if (
      typeof parsed === 'object' &&
      parsed !== null &&
      'token' in parsed &&
      typeof parsed.token === 'string'
    ) {
      return parsed.token;
    }
  } catch {
    return null;
  }
  return null;
};

http.interceptors.request.use((config) => {
  if (config.url?.startsWith(PRIVATE_API_PREFIX)) {
    const token = readStoredToken();
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
  }
  return config;
});

http.interceptors.response.use(
  (response) => response,
  (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401) {
      localStorage.removeItem(SESSION_STORAGE_KEY);
      window.location.href = '/login';
    }
    return Promise.reject(error);
  },
);

export const doGet = async <T>(url: string): Promise<T> => {
  const response = await http.get<T>(url);
  return response.data;
};

export const doPatch = async <T>(url: string, body?: unknown): Promise<T> => {
  const response = await http.patch<T>(url, body);
  return response.data;
};

export const doPut = async <T>(url: string, body?: unknown): Promise<T> => {
  const response = await http.put<T>(url, body);
  return response.data;
};

export const doPost = async <T>(url: string, body: unknown): Promise<T> => {
  const response = await http.post<T>(url, body);
  return response.data;
};
