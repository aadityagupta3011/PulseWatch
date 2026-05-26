import { Bell, X } from 'lucide-react';

export default function LiveNotifications({ notifications, onDismiss }) {
  if (!notifications.length) {
    return null;
  }

  return (
    <div className="fixed bottom-4 right-4 z-40 w-full max-w-sm space-y-3 px-4 sm:px-0">
      {notifications.slice(0, 4).map((notification) => (
        <article key={notification.id} className="rounded-lg border border-slate-200 bg-white p-4 shadow-lg">
          <div className="flex items-start justify-between gap-3">
            <div className="flex items-start gap-3">
              <div className="grid h-8 w-8 shrink-0 place-items-center rounded-md bg-amber-100 text-amber-700">
                <Bell size={16} />
              </div>
              <div>
                <p className="text-sm font-semibold text-ink">{notification.title}</p>
                <p className="mt-1 text-sm text-slate-600">{notification.body}</p>
              </div>
            </div>
            <button className="rounded-md p-1 text-slate-400 hover:bg-slate-100" onClick={() => onDismiss(notification.id)}>
              <X size={16} />
            </button>
          </div>
        </article>
      ))}
    </div>
  );
}
