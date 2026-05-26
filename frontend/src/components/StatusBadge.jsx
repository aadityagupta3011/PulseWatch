export default function StatusBadge({ status }) {
  const normalized = String(status || '').toLowerCase();
  const color = normalized.includes('open')
    ? 'bg-red-100 text-red-800'
    : normalized.includes('critical')
      ? 'bg-red-100 text-red-800'
      : normalized.includes('high')
        ? 'bg-orange-100 text-orange-800'
        : normalized.includes('medium')
          ? 'bg-amber-100 text-amber-800'
          : normalized.includes('low')
            ? 'bg-slate-100 text-slate-700'
    : normalized.includes('down') || normalized.includes('timeout')
      ? 'bg-red-100 text-red-800'
      : normalized.includes('degraded')
        ? 'bg-amber-100 text-amber-800'
        : normalized.includes('up') || normalized.includes('active')
          ? 'bg-teal-100 text-teal-800'
    : normalized.includes('resolved')
      ? 'bg-teal-100 text-teal-800'
      : 'bg-slate-100 text-slate-700';

  return (
    <span className={`inline-flex rounded-full px-2.5 py-1 text-xs font-semibold ${color}`}>
      {status}
    </span>
  );
}
