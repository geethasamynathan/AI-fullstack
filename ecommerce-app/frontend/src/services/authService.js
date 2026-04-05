import { api } from '../api/client';

export async function login(body) {
  const { data } = await api.post('/api/auth/login', body);
  return data;
}

export async function register(body) {
  const { data } = await api.post('/api/auth/register', body);
  return data;
}
