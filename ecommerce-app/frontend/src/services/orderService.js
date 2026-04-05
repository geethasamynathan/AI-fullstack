import { api } from '../api/client';

export async function fetchMyOrders(params) {
  const { data } = await api.get('/api/orders', { params });
  return data;
}

export async function fetchOrder(id) {
  const { data } = await api.get(`/api/orders/${id}`);
  return data;
}
