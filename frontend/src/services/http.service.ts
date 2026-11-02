import axios from 'axios';

const baseURL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080';

export const http = axios.create({
  baseURL,
  headers: { 'Content-Type': 'application/json' },
});

export const doGet = async <T>(url: string): Promise<T> => {
  const response = await http.get<T>(url);
  return response.data;
};

export const doPost = async <T, B>(url: string, body: B): Promise<T> => {
  const response = await http.post<T>(url, body);
  return response.data;
};
