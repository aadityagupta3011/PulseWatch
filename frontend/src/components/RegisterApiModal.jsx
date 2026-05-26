import { X } from 'lucide-react';
import { useState } from 'react';

const initialForm = {
  name: '',
  url: '',
  httpMethod: 'GET',
  headersText: '',
  timeoutMs: 5000,
  expectedStatus: 200,
  checkIntervalSeconds: 60,
  environment: 'DEV',
  latencyThresholdMs: 1000,
  active: true
};

export default function RegisterApiModal({ open, onClose, onCreate }) {
  const [form, setForm] = useState(initialForm);
  const [error, setError] = useState('');

  if (!open) {
    return null;
  }

  function parseHeaders() {
    if (!form.headersText.trim()) {
      return {};
    }
    return form.headersText.split('\n').reduce((acc, line) => {
      const [key, ...rest] = line.split(':');
      if (key?.trim() && rest.length) {
        acc[key.trim()] = rest.join(':').trim();
      }
      return acc;
    }, {});
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    try {
      await onCreate({
        name: form.name,
        url: form.url,
        httpMethod: form.httpMethod,
        headers: parseHeaders(),
        timeoutMs: Number(form.timeoutMs),
        expectedStatus: Number(form.expectedStatus),
        checkIntervalSeconds: Number(form.checkIntervalSeconds),
        environment: form.environment,
        latencyThresholdMs: Number(form.latencyThresholdMs),
        active: form.active
      });
      setForm(initialForm);
      onClose();
    } catch {
      setError('Unable to register API. Check the monitor details and your role.');
    }
  }

  return (
    <div className="fixed inset-0 z-50 grid place-items-center bg-slate-950/40 px-4">
      <section className="w-full max-w-2xl rounded-lg bg-white shadow-xl">
        <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
          <h2 className="text-base font-semibold text-ink">Register API</h2>
          <button className="rounded-md p-2 text-slate-500 hover:bg-slate-100" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>
        <form className="grid gap-4 p-5 md:grid-cols-2" onSubmit={handleSubmit}>
          {error && <p className="md:col-span-2 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
          <label className="block">
            <span className="text-sm font-medium text-slate-700">API name</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" required
              value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Environment</span>
            <select className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2"
              value={form.environment} onChange={(event) => setForm({ ...form, environment: event.target.value })}>
              <option value="DEV">Dev</option>
              <option value="STAGING">Staging</option>
              <option value="PROD">Prod</option>
            </select>
          </label>
          <label className="block md:col-span-2">
            <span className="text-sm font-medium text-slate-700">Endpoint URL</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="url" required
              value={form.url} onChange={(event) => setForm({ ...form, url: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Method</span>
            <select className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2"
              value={form.httpMethod} onChange={(event) => setForm({ ...form, httpMethod: event.target.value })}>
              {['GET', 'POST', 'PUT', 'PATCH', 'DELETE', 'HEAD'].map((method) => <option key={method}>{method}</option>)}
            </select>
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Expected status</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="number" min="100" max="599"
              value={form.expectedStatus} onChange={(event) => setForm({ ...form, expectedStatus: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Timeout limit</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="number" min="500" max="60000"
              value={form.timeoutMs} onChange={(event) => setForm({ ...form, timeoutMs: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Monitoring interval</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="number" min="15" max="86400"
              value={form.checkIntervalSeconds} onChange={(event) => setForm({ ...form, checkIntervalSeconds: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Latency threshold</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="number" min="50" max="120000"
              value={form.latencyThresholdMs} onChange={(event) => setForm({ ...form, latencyThresholdMs: event.target.value })} />
          </label>
          <label className="block md:col-span-2">
            <span className="text-sm font-medium text-slate-700">Headers</span>
            <textarea className="mt-1 min-h-24 w-full rounded-md border border-slate-300 px-3 py-2"
              placeholder="Authorization: Bearer token&#10;X-Trace-Source: pulsewatch"
              value={form.headersText} onChange={(event) => setForm({ ...form, headersText: event.target.value })} />
          </label>
          <label className="flex items-center gap-2 text-sm text-slate-700">
            <input type="checkbox" checked={form.active} onChange={(event) => setForm({ ...form, active: event.target.checked })} />
            Active monitor
          </label>
          <div className="flex justify-end gap-3 md:col-span-2">
            <button className="rounded-md border border-slate-300 px-4 py-2 text-sm font-semibold text-slate-700" type="button" onClick={onClose}>Cancel</button>
            <button className="rounded-md bg-ink px-4 py-2 text-sm font-semibold text-white" type="submit">Create monitor</button>
          </div>
        </form>
      </section>
    </div>
  );
}
