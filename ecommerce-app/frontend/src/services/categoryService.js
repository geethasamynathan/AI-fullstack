import { api } from '../api/client';

export async function fetchCategories() {
  const { data } = await api.get('/api/categories');
  return data;
}
