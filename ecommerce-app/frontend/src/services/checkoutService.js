import { api } from '../api/client';

export async function checkout(payload) {
  const { data } = await api.post('/api/checkout', payload);
  return data;
}
