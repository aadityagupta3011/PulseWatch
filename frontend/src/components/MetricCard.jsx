export default function MetricCard({ label, value, tone = 'neutral' }) {
  const toneClass = {
    neutral: 'border-slate-200 bg-white',
    healthy: 'border-teal-200 bg-teal-50',
    warning: 'border-amber-200 bg-amber-50',
    danger: 'border-red-200 bg-red-50'
  }[tone];

  return (
    <section className={`rounded-lg border p-5 shadow-sm ${toneClass}`}>
      <p className="text-sm font-medium text-slate-500">{label}</p>
      <p className="mt-3 text-3xl font-semibold text-ink">{value}</p>
    </section>
  );
}
