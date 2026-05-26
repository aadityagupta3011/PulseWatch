import apiClient from './client';

export async function fetchDashboardSummary() {
  const { data } = await apiClient.get('/monitoring/dashboard');
  return data.data;
}

export async function fetchMonitoredApis() {
  const { data } = await apiClient.get('/monitored-apis');
  return data.data;
}

export async function createMonitoredApi(payload) {
  const { data } = await apiClient.post('/monitored-apis', payload);
  return data.data;
}

export async function fetchIncidents() {
  const { data } = await apiClient.get('/incidents');
  return data.data;
}
