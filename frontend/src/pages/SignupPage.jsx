import { Activity } from 'lucide-react';
import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { useAuth } from '../auth/AuthContext';

export default function SignupPage() {
  const { register, isAuthenticated } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '' });
  const [error, setError] = useState('');

  if (isAuthenticated) {
    return <Navigate to="/" replace />;
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    try {
      await register(form);
      navigate('/', { replace: true });
    } catch {
      setError('Unable to create account. Check the details and try again.');
    }
  }

  return (
    <main className="grid min-h-screen place-items-center bg-slate-100 px-4">
      <section className="w-full max-w-md rounded-lg border border-slate-200 bg-white p-8 shadow-sm">
        <div className="mb-8 flex items-center gap-3">
          <div className="grid h-10 w-10 place-items-center rounded-lg bg-accent text-white">
            <Activity size={22} />
          </div>
          <div>
            <h1 className="text-xl font-semibold text-ink">Create account</h1>
            <p className="text-sm text-slate-500">New accounts start with viewer access</p>
          </div>
        </div>
        {error && <p className="mb-4 rounded-md bg-red-50 px-3 py-2 text-sm text-red-700">{error}</p>}
        <form className="space-y-4" onSubmit={handleSubmit}>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Full name</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" required
              value={form.fullName} onChange={(event) => setForm({ ...form, fullName: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Email</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="email" required
              value={form.email} onChange={(event) => setForm({ ...form, email: event.target.value })} />
          </label>
          <label className="block">
            <span className="text-sm font-medium text-slate-700">Password</span>
            <input className="mt-1 w-full rounded-md border border-slate-300 px-3 py-2" type="password" minLength={8} required
              value={form.password} onChange={(event) => setForm({ ...form, password: event.target.value })} />
          </label>
          <button className="w-full rounded-md bg-ink px-4 py-2 font-semibold text-white" type="submit">Sign up</button>
        </form>
        <p className="mt-5 text-sm text-slate-600">
          Already registered? <Link className="font-semibold text-accent" to="/login">Login</Link>
        </p>
      </section>
    </main>
  );
}
