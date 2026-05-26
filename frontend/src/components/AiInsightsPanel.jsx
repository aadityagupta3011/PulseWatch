import { Brain, Lightbulb } from 'lucide-react';
import StatusBadge from './StatusBadge';

export default function AiInsightsPanel({ insights }) {
  return (
    <section className="rounded-lg border border-slate-200 bg-white shadow-sm">
      <div className="flex items-center justify-between border-b border-slate-200 px-5 py-4">
        <div>
          <h2 className="text-base font-semibold text-ink">AI incident intelligence</h2>
          <p className="text-sm text-slate-500">Root cause summaries, confidence, and recommendations</p>
        </div>
        <Brain className="text-accent" size={22} />
      </div>
      <div className="grid gap-4 p-5 lg:grid-cols-2">
        {insights.length === 0 && (
          <p className="text-sm text-slate-500">AI insights will appear after incidents are analyzed.</p>
        )}
        {insights.map((insight) => (
          <article key={insight.id} className="rounded-lg border border-slate-200 p-4">
            <div className="flex items-start justify-between gap-3">
              <div>
                <p className="text-sm font-semibold text-ink">{insight.apiName}</p>
                <p className="mt-1 text-sm text-slate-600">{insight.summary}</p>
              </div>
              <StatusBadge status={insight.severity} />
            </div>
            <div className="mt-3 flex items-center gap-2 text-sm text-slate-500">
              <Lightbulb size={16} className="text-warning" />
              <span>{Math.round((insight.confidenceScore || 0) * 100)}% confidence</span>
            </div>
            <p className="mt-3 text-sm font-medium text-slate-700">Probable root cause</p>
            <p className="mt-1 text-sm text-slate-600">{insight.probableRootCause}</p>
            <div className="mt-3 flex flex-wrap gap-2">
              {(insight.affectedServices || []).map((service) => (
                <span key={service} className="rounded-full bg-slate-100 px-2.5 py-1 text-xs font-semibold text-slate-700">
                  {service}
                </span>
              ))}
            </div>
            <ul className="mt-3 space-y-1 text-sm text-slate-600">
              {(insight.recommendations || []).slice(0, 3).map((recommendation) => (
                <li key={recommendation}>- {recommendation}</li>
              ))}
            </ul>
          </article>
        ))}
      </div>
    </section>
  );
}
