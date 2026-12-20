import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { FolderGit2, RefreshCw, Search, Star, Lock, Globe, GitBranch, Loader2 } from 'lucide-react';
import { githubService } from '../services/githubService';
import { extractErrorMessage } from '../services/api';
import { useToast } from '../context/ToastContext';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';

export default function RepositoriesPage() {
  const [repos, setRepos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');
  const toast = useToast();

  const loadRepos = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await githubService.listRepositories();
      setRepos(data || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadRepos();
  }, [loadRepos]);

  const handleSync = async () => {
    setSyncing(true);
    try {
      const synced = await githubService.syncRepositories();
      setRepos(synced || []);
      toast.success(`Synced ${synced.length} repositories`);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSyncing(false);
    }
  };

  const filtered = repos.filter(
    (r) =>
      r.fullName?.toLowerCase().includes(query.toLowerCase()) ||
      r.primaryLanguage?.toLowerCase().includes(query.toLowerCase())
  );

  if (loading) return <LoadingSpinner label="Loading repositories..." />;
  if (error) return <ErrorState message={error} onRetry={loadRepos} />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Repositories</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Select a repository to inspect branches and Pull Requests.
          </p>
        </div>
        <button onClick={handleSync} disabled={syncing} className="btn-primary shrink-0">
          {syncing ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
          {syncing ? 'Syncing...' : 'Sync from GitHub'}
        </button>
      </div>

      {repos.length > 0 && (
        <div className="relative max-w-md">
          <Search className="h-4 w-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            className="input-field pl-9"
            placeholder="Filter by name or language..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
      )}

      {filtered.length === 0 ? (
        <EmptyState
          icon={FolderGit2}
          title="No repositories found"
          description="Connect your GitHub account and click 'Sync from GitHub' to load accessible repositories."
          action={
            <button onClick={handleSync} className="btn-primary">
              <RefreshCw className="h-4 w-4" />
              Sync Repositories
            </button>
          }
        />
      ) : (
        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
          {filtered.map((repo) => (
            <Link
              key={repo.id}
              to={`/repositories/${repo.id}`}
              className="card p-5 hover:border-indigo-400 dark:hover:border-indigo-600 transition-colors flex flex-col justify-between gap-4"
            >
              <div>
                <div className="flex items-start justify-between gap-2">
                  <h3 className="text-sm font-semibold text-slate-900 dark:text-white break-all">{repo.fullName}</h3>
                  {repo.isPrivate ? (
                    <Lock className="h-4 w-4 text-amber-500 shrink-0" />
                  ) : (
                    <Globe className="h-4 w-4 text-slate-400 shrink-0" />
                  )}
                </div>
                <p className="mt-1.5 text-xs text-slate-500 dark:text-slate-400 line-clamp-2">
                  {repo.description || 'No description provided.'}
                </p>
              </div>
              <div className="flex items-center justify-between text-xs text-slate-500 dark:text-slate-400 pt-2 border-t border-slate-100 dark:border-slate-800">
                <div className="flex items-center gap-3">
                  {repo.primaryLanguage && (
                    <span className="font-medium text-indigo-600 dark:text-indigo-400">{repo.primaryLanguage}</span>
                  )}
                  <span className="inline-flex items-center gap-1">
                    <GitBranch className="h-3.5 w-3.5" /> {repo.defaultBranch}
                  </span>
                </div>
                <span className="inline-flex items-center gap-1">
                  <Star className="h-3.5 w-3.5" /> {repo.starsCount}
                </span>
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
