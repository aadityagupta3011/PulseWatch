import apiClient from './client';

export async function login(credentials) {
  const { data } = await apiClient.post('/auth/login', credentials);
  return data.data;
}

export async function signup(payload) {
  const { data } = await apiClient.post('/auth/register', payload);
  return data.data;
}

export async function refreshSession() {
  const { data } = await apiClient.post('/auth/refresh', {});
  return data.data;
}

export async function logout() {
  await apiClient.post('/auth/logout', {});
}

export async function fetchCurrentUser() {
  const { data } = await apiClient.get('/auth/me');
  return data.data;
}
