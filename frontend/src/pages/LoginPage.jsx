import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Loader2, LogIn } from 'lucide-react';
import AuthLayout from '../layouts/AuthLayout';
import { useAuth } from '../context/AuthContext';
import { useToast } from '../context/ToastContext';
import { extractErrorMessage } from '../services/api';

export default function LoginPage() {
  const [form, setForm] = useState({ email: '', password: '' });
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');
  const { loginDemo } = useAuth();
  const toast = useToast();
  const navigate = useNavigate();

  const handleDemoLogin = async (email) => {
    setError('');
    setSubmitting(true);
    try {
      loginDemo(email);
      toast.success('Entered Demo Mode');
      navigate('/dashboard');
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to start Demo Mode.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    return handleDemoLogin(form.email);
  };

  return (
    <AuthLayout>
      <div className="card p-8">
        <h2 className="text-2xl font-bold text-slate-900 dark:text-white">Sign in</h2>
        <p className="mt-1 text-sm text-slate-500 dark:text-slate-400">
          Access your AI code reviews and connected repositories.
        </p>

        <div role="status" className="mt-4 rounded-lg border border-indigo-200 bg-indigo-50 dark:bg-indigo-950/40 dark:border-indigo-900 px-3 py-2.5 text-sm text-indigo-700 dark:text-indigo-300">
          <span className="font-semibold">Demo Mode</span>: use any email and password; no account or backend connection is needed.
        </div>

        {error && (
          <div className="mt-4 rounded-lg border border-rose-200 bg-rose-50 dark:bg-rose-950/40 dark:border-rose-900 px-3 py-2.5 text-sm text-rose-700 dark:text-rose-300">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="mt-6 space-y-4">
          <div>
            <label htmlFor="email" className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1.5">
              Email Address
            </label>
            <input
              id="email"
              type="email"
              required
              autoComplete="email"
              className="input-field"
              placeholder="developer@company.com"
              value={form.email}
              onChange={(e) => setForm({ ...form, email: e.target.value })}
            />
          </div>

          <div>
            <label htmlFor="password" className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1.5">
              Password
            </label>
            <input
              id="password"
              type="password"
              required
              autoComplete="current-password"
              className="input-field"
              placeholder="Enter your password"
              value={form.password}
              onChange={(e) => setForm({ ...form, password: e.target.value })}
            />
          </div>

          <button type="submit" disabled={submitting} className="btn-primary w-full py-2.5">
            {submitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <LogIn className="h-4 w-4" />}
            {submitting ? 'Signing in...' : 'Sign in'}
          </button>
        </form>

        <button
          type="button"
          disabled={submitting}
          onClick={() => handleDemoLogin()}
          className="btn-secondary mt-3 w-full py-2.5"
        >
          Log in without credentials
        </button>

        <p className="mt-6 text-center text-sm text-slate-500 dark:text-slate-400">
          Don&apos;t have an account?{' '}
          <Link to="/register" className="font-medium text-indigo-600 hover:text-indigo-500 dark:text-indigo-400">
            Create one
          </Link>
        </p>
      </div>
    </AuthLayout>
  );
}
