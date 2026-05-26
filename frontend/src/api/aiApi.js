import apiClient from './client';

export async function fetchAiInsights() {
  const { data } = await apiClient.get('/ai/insights');
  return data.data;
}
