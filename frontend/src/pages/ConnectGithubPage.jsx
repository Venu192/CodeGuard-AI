import React, { useEffect, useState } from 'react';
import { Github, ShieldCheck, Unlink, RefreshCw, Loader2 } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { githubService } from '../services/githubService';
import { extractErrorMessage } from '../services/api';
import { useToast } from '../context/ToastContext';
import { useAuth } from '../context/AuthContext';
import LoadingSpinner from '../components/LoadingSpinner';
import { formatDateTime } from '../utils/formatters';

export default function ConnectGithubPage() {
  const [account, setAccount] = useState(null);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [syncing, setSyncing] = useState(false);
  const [form, setForm] = useState({ accessToken: '', webhookSecret: '' });
  const toast = useToast();
  const { refreshProfile } = useAuth();
  const navigate = useNavigate();

  const loadAccount = async () => {
    setLoading(true);
    try {
      const data = await githubService.getAccount();
      setAccount(data);
    } catch {
      setAccount(null);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAccount();
  }, []);

  const handleConnect = async (e) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      const connected = await githubService.connectAccount(form);
      setAccount(connected);
      setForm({ accessToken: '', webhookSecret: '' });
      await refreshProfile();
      toast.success(`Connected GitHub account @${connected.githubUsername}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to connect GitHub account.'));
    } finally {
      setSubmitting(false);
    }
  };

  const handleDisconnect = async () => {
    try {
      await githubService.disconnectAccount();
      setAccount(null);
      await refreshProfile();
      toast.info('GitHub account disconnected');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleSyncRepos = async () => {
    setSyncing(true);
    try {
      const repos = await githubService.syncRepositories();
      toast.success(`Synced ${repos.length} repositories from GitHub`);
      navigate('/repositories');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSyncing(false);
    }
  };

  if (loading) return <LoadingSpinner label="Checking GitHub connection..." />;

  return (
    <div className="max-w-2xl space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Connect GitHub</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Connect your GitHub Personal Access Token (PAT) to sync repositories, read Pull Requests, and publish AI review comments.
        </p>
      </div>

      {account ? (
        <div className="card p-6 space-y-5">
          <div className="flex items-center justify-between gap-4">
            <div className="flex items-center gap-4">
              {account.avatarUrl ? (
                <img src={account.avatarUrl} alt={account.githubUsername} className="h-12 w-12 rounded-full border border-slate-200 dark:border-slate-700" />
              ) : (
                <div className="h-12 w-12 rounded-full bg-slate-900 text-white flex items-center justify-center">
                  <Github className="h-6 w-6" />
                </div>
              )}
              <div>
                <h2 className="text-base font-semibold text-slate-900 dark:text-white">
                  {account.displayName || account.githubUsername}
                </h2>
                <p className="text-sm text-slate-500">@{account.githubUsername}</p>
              </div>
            </div>
            <span className="inline-flex items-center gap-1.5 rounded-full bg-emerald-100 text-emerald-800 dark:bg-emerald-950/60 dark:text-emerald-300 px-3 py-1 text-xs font-semibold">
              <ShieldCheck className="h-3.5 w-3.5" /> Connected
            </span>
          </div>

          <div className="grid sm:grid-cols-2 gap-3 text-xs bg-slate-50 dark:bg-slate-800/50 rounded-lg p-4">
            <div>
              <span className="text-slate-500">Stored Token (AES-256 encrypted)</span>
              <p className="font-mono font-semibold text-slate-900 dark:text-white mt-0.5">
                ••••••••••••{account.tokenLastFour}
              </p>
            </div>
            <div>
              <span className="text-slate-500">Connected At</span>
              <p className="font-medium text-slate-900 dark:text-white mt-0.5">{formatDateTime(account.connectedAt)}</p>
            </div>
          </div>

          <div className="flex flex-wrap gap-3">
            <button onClick={handleSyncRepos} disabled={syncing} className="btn-primary">
              {syncing ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
              {syncing ? 'Syncing Repositories...' : 'Sync Repositories Now'}
            </button>
            <button onClick={handleDisconnect} className="btn-secondary text-rose-600 dark:text-rose-400">
              <Unlink className="h-4 w-4" />
              Disconnect
            </button>
          </div>
        </div>
      ) : (
        <div className="card p-6 space-y-5">
          <div className="rounded-lg bg-indigo-50 dark:bg-indigo-950/40 border border-indigo-200 dark:border-indigo-900 p-4 text-xs text-indigo-900 dark:text-indigo-200 space-y-1">
            <p className="font-semibold">Required GitHub Token Permissions</p>
            <p>
              Create a Personal Access Token (classic with <code className="font-mono">repo</code> scope, or fine-grained with Pull requests & Contents read/write).
              Your token is encrypted with AES-256-GCM before being stored in PostgreSQL and is never returned in plain text.
            </p>
          </div>

          <form onSubmit={handleConnect} className="space-y-4">
            <div>
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                GitHub Personal Access Token
              </label>
              <input
                type="password"
                required
                className="input-field font-mono"
                placeholder="ghp_xxxxxxxxxxxxxxxxxxxx"
                value={form.accessToken}
                onChange={(e) => setForm({ ...form, accessToken: e.target.value })}
              />
            </div>

            <div>
              <label className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1.5">
                Webhook Secret (optional)
              </label>
              <input
                type="password"
                className="input-field font-mono"
                placeholder="Used to verify X-Hub-Signature-256 webhook events"
                value={form.webhookSecret}
                onChange={(e) => setForm({ ...form, webhookSecret: e.target.value })}
              />
            </div>

            <button type="submit" disabled={submitting} className="btn-primary">
              {submitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <Github className="h-4 w-4" />}
              {submitting ? 'Verifying & Encrypting...' : 'Connect GitHub Account'}
            </button>
          </form>
        </div>
      )}

      <div className="card p-5 space-y-2 text-xs text-slate-600 dark:text-slate-400">
        <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Webhook Endpoint URL</h3>
        <p>Configure this URL in your GitHub Repository Settings &rarr; Webhooks (<code className="font-mono">application/json</code>, Pull requests event):</p>
        <pre className="rounded-lg bg-slate-950 text-slate-100 p-3 font-mono overflow-x-auto">
          POST https://your-public-domain/api/webhooks/github
        </pre>
      </div>
    </div>
  );
}
