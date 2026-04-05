import { api } from '../api/client';

export async function fetchProducts(params) {
  const { data } = await api.get('/api/products', { params });
  return data;
}

export async function fetchProduct(id) {
  const { data } = await api.get(`/api/products/${id}`);
  return data;
}
