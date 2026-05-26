import { Activity, AlertTriangle, Gauge, RefreshCw, Server, TrendingDown } from 'lucide-react';
import { useEffect, useMemo, useState } from 'react';
import { Area, AreaChart, Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { fetchAiInsights } from '../api/aiApi';
import { createMonitoredApi, fetchDashboardSummary, fetchIncidents, fetchMonitoredApis } from '../api/monitoringApi';
import { createRealtimeClient } from '../api/realtimeClient';
import { useAuth } from '../auth/AuthContext';
import AiInsightsPanel from '../components/AiInsightsPanel';
import LiveNotifications from '../components/LiveNotifications';
import MetricCard from '../components/MetricCard';
import RegisterApiModal from '../components/RegisterApiModal';
import StatusBadge from '../components/StatusBadge';

export default function DashboardPage() {
  const { user, signOut } = useAuth();
  const [summary, setSummary] = useState(null);
  const [apis, setApis] = useState([]);
  const [incidents, setIncidents] = useState([]);
  const [error, setError] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [lastRefresh, setLastRefresh] = useState(null);
  const [notifications, setNotifications] = useState([]);
  const [liveEvents, setLiveEvents] = useState([]);
  const [aiInsights, setAiInsights] = useState([]);

  async function loadDashboard() {
    setError('');
    return Promise.all([fetchDashboardSummary(), fetchMonitoredApis(), fetchIncidents(), fetchAiInsights()])
      .then(([summaryData, apiData, incidentData, insightData]) => {
        setSummary(summaryData);
        setApis(apiData);
        setIncidents(incidentData);
        setAiInsights(insightData);
        setLastRefresh(new Date());
      });
  }

  useEffect(() => {
    loadDashboard()
      .catch(() => setError('Unable to load live backend data. Check authentication and API availability.'));
    const interval = window.setInterval(() => {
      loadDashboard().catch(() => setError('Live refresh failed. Retrying on next interval.'));
    }, 15000);
    return () => window.clearInterval(interval);
  }, []);

  useEffect(() => {
    const client = createRealtimeClient({
      onHealth: (event) => {
        setLiveEvents((current) => [
          ...current.slice(-11),
          {
            time: new Date(event.checkedAt).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
            latency: event.latencyMs,
            failures: event.healthy ? 0 : 1
          }
        ]);
        setSummary((current) => {
          if (!current?.apiStatuses) {
            return current;
          }
          return {
            ...current,
            apiStatuses: current.apiStatuses.map((status) => status.id === event.monitoredApiId
              ? {
                  ...status,
                  availabilityStatus: event.availabilityStatus,
                  lastStatusCode: event.statusCode,
                  lastLatencyMs: event.latencyMs,
                  lastCheckedAt: event.checkedAt
                }
              : status)
          };
        });
      },
      onIncident: (event) => {
        setNotifications((current) => [
          {
            id: `incident-${event.incidentId}-${Date.now()}`,
            title: 'Incident update',
            body: `${event.severity}: ${event.title}`
          },
          ...current
        ]);
        loadDashboard().catch(() => {});
      },
      onAlert: (event) => {
        setNotifications((current) => [
          {
            id: `alert-${event.alertId}-${Date.now()}`,
            title: `${event.channel} alert queued`,
            body: event.message?.slice(0, 120) || 'A new alert was generated.'
          },
          ...current
        ]);
      },
      onLatencySpike: (event) => {
        setNotifications((current) => [
          {
            id: `latency-${event.monitoredApiId}-${Date.now()}`,
            title: 'Latency spike',
            body: `${event.apiName} responded in ${event.latencyMs} ms`
          },
          ...current
        ]);
      },
      onAiInsight: (event) => {
        setNotifications((current) => [
          {
            id: `ai-${event.insightId}-${Date.now()}`,
            title: 'AI insight ready',
            body: `${event.severity}: ${event.summary}`
          },
          ...current
        ]);
        fetchAiInsights().then(setAiInsights).catch(() => {});
      }
    });
    client.activate();
    return () => client.deactivate();
  }, []);

  const uptime = useMemo(() => `${(summary?.uptimePercentage ?? 100).toFixed(2)}%`, [summary]);
  const latency = useMemo(() => `${Math.round(summary?.averageLatencyMs ?? 0)} ms`, [summary]);
  const trend = useMemo(() => {
    const base = (summary?.latencyTrend || []).map((point) => ({
    time: new Date(point.timestamp).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' }),
    latency: Math.round(point.averageLatencyMs),
    failures: point.failures
    }));
    return liveEvents.length ? [...base, ...liveEvents].slice(-12) : base;
  }, [summary, liveEvents]);

  async function handleCreate(payload) {
    await createMonitoredApi(payload);
    await loadDashboard();
  }

  return (
    <main className="min-h-screen">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-7xl items-center justify-between px-6 py-4">
          <div className="flex items-center gap-3">
            <div className="grid h-10 w-10 place-items-center rounded-lg bg-accent text-white">
              <Activity size={22} />
            </div>
            <div>
              <h1 className="text-xl font-semibold tracking-normal text-ink">PulseWatch</h1>
              <p className="text-sm text-slate-500">API monitoring operations console</p>
            </div>
          </div>
          <div className="flex items-center gap-3">
            <div className="hidden text-right sm:block">
              <p className="text-sm font-semibold text-ink">{user?.fullName}</p>
              <p className="text-xs text-slate-500">{user?.roles?.join(', ')}</p>
            </div>
            <button className="rounded-md bg-ink px-4 py-2 text-sm font-semibold text-white" onClick={() => setModalOpen(true)}>New monitor</button>
            <button className="rounded-md border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700" onClick={signOut}>
              Logout
            </button>
          </div>
        </div>
      </header>

      <div className="mx-auto max-w-7xl px-6 py-8">
        {error && (
          <div className="mb-6 rounded-lg border border-amber-200 bg-amber-50 px-4 py-3 text-sm text-amber-800">
            {error}
          </div>
        )}

        <section className="grid gap-4 md:grid-cols-4">
          <MetricCard label="Monitored APIs" value={summary?.monitoredApis ?? apis.length} />
          <MetricCard label="Active APIs" value={summary?.activeApis ?? apis.filter((api) => api.active).length} tone="healthy" />
          <MetricCard label="Open incidents" value={summary?.openIncidents ?? incidents.length} tone={incidents.length ? 'danger' : 'neutral'} />
          <MetricCard label="Uptime" value={uptime} tone="healthy" />
        </section>

        <div className="mt-4 flex items-center justify-between text-sm text-slate-500">
          <span>{lastRefresh ? `Last refreshed ${lastRefresh.toLocaleTimeString()}` : 'Waiting for live data'}</span>
          <button className="inline-flex items-center gap-2 rounded-md border border-slate-300 bg-white px-3 py-2 font-semibold text-slate-700"
            onClick={() => loadDashboard().catch(() => setError('Manual refresh failed.'))}>
            <RefreshCw size={16} /> Refresh
          </button>
        </div>

        <section className="mt-8 grid gap-6 lg:grid-cols-[1.45fr_1fr]">
          <div className="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
            <div className="mb-5 flex items-center justify-between">
              <div>
                <h2 className="text-base font-semibold text-ink">Latency trend</h2>
                <p className="text-sm text-slate-500">Average observed latency: {latency}</p>
              </div>
              <Gauge className="text-accent" size={22} />
            </div>
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={trend}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                  <XAxis dataKey="time" stroke="#64748b" />
                  <YAxis stroke="#64748b" />
                  <Tooltip />
                  <Area type="monotone" dataKey="latency" stroke="#0f766e" fill="#ccfbf1" />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </div>

          <div className="rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
            <div className="mb-5 flex items-center justify-between">
              <h2 className="text-base font-semibold text-ink">Recent incidents</h2>
              <AlertTriangle className="text-warning" size={22} />
            </div>
            <div className="space-y-3">
              {incidents.length === 0 && <p className="text-sm text-slate-500">No incidents reported.</p>}
              {incidents.map((incident) => (
                <article key={incident.id} className="rounded-lg border border-slate-200 p-4">
                  <div className="flex items-start justify-between gap-4">
                    <p className="text-sm font-semibold text-ink">{incident.title}</p>
                    <StatusBadge status={incident.status} />
                  </div>
                  <p className="mt-2 line-clamp-3 text-sm text-slate-600">{incident.aiSummary}</p>
                </article>
              ))}
            </div>
          </div>
        </section>

        <div className="mt-8">
          <AiInsightsPanel insights={aiInsights} />
        </div>

        <section className="mt-8 rounded-lg border border-slate-200 bg-white p-5 shadow-sm">
          <div className="mb-5 flex items-center justify-between">
            <div>
              <h2 className="text-base font-semibold text-ink">Failure trend</h2>
              <p className="text-sm text-slate-500">Recent failed checks by monitoring window</p>
            </div>
            <TrendingDown className="text-danger" size={22} />
          </div>
          <div className="h-56">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={trend}>
                <CartesianGrid strokeDasharray="3 3" stroke="#e2e8f0" />
                <XAxis dataKey="time" stroke="#64748b" />
                <YAxis stroke="#64748b" />
                <Tooltip />
                <Bar dataKey="failures" fill="#b91c1c" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section className="mt-8 rounded-lg border border-slate-200 bg-white shadow-sm">
          <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
            <h2 className="text-base font-semibold text-ink">Registered APIs</h2>
            <Server className="text-slate-500" size={22} />
          </div>
          <div className="overflow-x-auto">
            <table className="w-full min-w-[760px] text-left text-sm">
              <thead className="bg-slate-50 text-slate-500">
                <tr>
                  <th className="px-5 py-3 font-semibold">Name</th>
                  <th className="px-5 py-3 font-semibold">Method</th>
                  <th className="px-5 py-3 font-semibold">URL</th>
                  <th className="px-5 py-3 font-semibold">Env</th>
                  <th className="px-5 py-3 font-semibold">Expected</th>
                  <th className="px-5 py-3 font-semibold">Latency</th>
                  <th className="px-5 py-3 font-semibold">Uptime</th>
                  <th className="px-5 py-3 font-semibold">Interval</th>
                  <th className="px-5 py-3 font-semibold">Status</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {apis.map((api) => {
                  const live = summary?.apiStatuses?.find((status) => status.id === api.id);
                  return (
                    <tr key={api.id}>
                      <td className="px-5 py-4 font-medium text-ink">{api.name}</td>
                      <td className="px-5 py-4 text-slate-600">{api.httpMethod}</td>
                      <td className="max-w-xs truncate px-5 py-4 text-slate-600">{api.url}</td>
                      <td className="px-5 py-4 text-slate-600">{api.environment}</td>
                      <td className="px-5 py-4 text-slate-600">{api.expectedStatus}</td>
                      <td className="px-5 py-4 text-slate-600">{live?.lastLatencyMs ?? 0} ms</td>
                      <td className="px-5 py-4 text-slate-600">{(live?.uptimePercentage ?? 100).toFixed(1)}%</td>
                      <td className="px-5 py-4 text-slate-600">{api.checkIntervalSeconds}s</td>
                      <td className="px-5 py-4"><StatusBadge status={live?.availabilityStatus || (api.active ? 'ACTIVE' : 'PAUSED')} /></td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </section>
      </div>
      <RegisterApiModal open={modalOpen} onClose={() => setModalOpen(false)} onCreate={handleCreate} />
      <LiveNotifications
        notifications={notifications}
        onDismiss={(id) => setNotifications((current) => current.filter((notification) => notification.id !== id))}
      />
    </main>
  );
}
