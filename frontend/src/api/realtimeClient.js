import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

export function createRealtimeClient({ onHealth, onIncident, onAlert, onLatencySpike, onAiInsight }) {
  const client = new Client({
    webSocketFactory: () => new SockJS('/api/ws'),
    reconnectDelay: 5000,
    debug: () => {}
  });

  client.onConnect = () => {
    client.subscribe('/topic/health', (message) => onHealth?.(JSON.parse(message.body)));
    client.subscribe('/topic/incidents', (message) => onIncident?.(JSON.parse(message.body)));
    client.subscribe('/topic/alerts', (message) => onAlert?.(JSON.parse(message.body)));
    client.subscribe('/topic/latency-spikes', (message) => onLatencySpike?.(JSON.parse(message.body)));
    client.subscribe('/topic/ai-insights', (message) => onAiInsight?.(JSON.parse(message.body)));
  };

  return client;
}
