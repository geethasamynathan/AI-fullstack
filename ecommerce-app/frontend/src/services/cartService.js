import { api } from '../api/client';

export async function getCart() {
  const { data } = await api.get('/api/cart');
  return data;
}

export async function addToCart(payload) {
  const { data } = await api.post('/api/cart/items', payload);
  return data;
}

export async function updateCartItem(cartItemId, payload) {
  const { data } = await api.put(`/api/cart/items/${cartItemId}`, payload);
  return data;
}

export async function removeCartItem(cartItemId) {
  const { data } = await api.delete(`/api/cart/items/${cartItemId}`);
  return data;
}
