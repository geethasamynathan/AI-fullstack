import { api } from '../api/client';

export async function adminListProducts(params) {
  const { data } = await api.get('/api/admin/products', { params });
  return data;
}

export async function adminGetProduct(id) {
  const { data } = await api.get(`/api/admin/products/${id}`);
  return data;
}

export async function adminCreateProduct(payload) {
  const { data } = await api.post('/api/admin/products', payload);
  return data;
}

export async function adminUpdateProduct(id, payload) {
  const { data } = await api.put(`/api/admin/products/${id}`, payload);
  return data;
}

export async function adminDeleteProduct(id) {
  await api.delete(`/api/admin/products/${id}`);
}

export async function adminListCategories() {
  const { data } = await api.get('/api/admin/categories');
  return data;
}

export async function adminCreateCategory(payload) {
  const { data } = await api.post('/api/admin/categories', payload);
  return data;
}

export async function adminUpdateCategory(id, payload) {
  const { data } = await api.put(`/api/admin/categories/${id}`, payload);
  return data;
}

export async function adminDeleteCategory(id) {
  await api.delete(`/api/admin/categories/${id}`);
}

export async function adminListUsers(params) {
  const { data } = await api.get('/api/admin/users', { params });
  return data;
}

export async function adminUpdateUserStatus(id, payload) {
  const { data } = await api.patch(`/api/admin/users/${id}/status`, payload);
  return data;
}

export async function adminListOrders(params) {
  const { data } = await api.get('/api/admin/orders', { params });
  return data;
}

export async function adminGetOrder(id) {
  const { data } = await api.get(`/api/admin/orders/${id}`);
  return data;
}

export async function adminUpdateOrderStatus(id, payload) {
  const { data } = await api.patch(`/api/admin/orders/${id}/status`, payload);
  return data;
}
