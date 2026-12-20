import React from 'react';
import { Sun, Moon, ShieldCheck, KeyRound, Webhook } from 'lucide-react';
import { useTheme } from '../context/ThemeContext';
import { Link } from 'react-router-dom';

export default function SettingsPage() {
  const { dark, toggleTheme } = useTheme();

  return (
    <div className="max-w-2xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Settings</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Application appearance, security notes, and integration configuration.
        </p>
      </div>

      <div className="card p-5 flex items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          {dark ? <Moon className="h-5 w-5 text-indigo-400" /> : <Sun className="h-5 w-5 text-amber-500" />}
          <div>
            <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Theme Mode</h3>
            <p className="text-xs text-slate-500">Currently using {dark ? 'Dark' : 'Light'} mode</p>
          </div>
        </div>
        <button onClick={toggleTheme} className="btn-secondary">
          Switch to {dark ? 'Light' : 'Dark'}
        </button>
      </div>

      <div className="card p-5 space-y-3">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
          <KeyRound className="h-4 w-4 text-indigo-500" /> API Keys & Environment Configuration
        </div>
        <p className="text-xs text-slate-600 dark:text-slate-400 leading-relaxed">
          For security, Anthropic API keys (<code className="font-mono">ANTHROPIC_API_KEY</code>), JWT signing secrets
          (<code className="font-mono">JWT_SECRET</code>), AES-256 encryption keys (<code className="font-mono">TOKEN_ENCRYPTION_KEY</code>),
          and PostgreSQL credentials are configured strictly on the backend via environment variables — never exposed in frontend code.
        </p>
      </div>

      <div className="card p-5 space-y-3">
        <div className="flex items-center gap-2 text-sm font-semibold text-slate-900 dark:text-white">
          <Webhook className="h-4 w-4 text-indigo-500" /> GitHub Integration & Webhooks
        </div>
        <p className="text-xs text-slate-600 dark:text-slate-400">
          Manage your connected GitHub Personal Access Token and webhook secret in the Connect GitHub page.
        </p>
        <Link to="/connect-github" className="btn-secondary inline-flex">
          <ShieldCheck className="h-4 w-4" /> Manage GitHub Connection
        </Link>
      </div>
    </div>
  );
}
