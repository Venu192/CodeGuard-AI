import React, { useEffect, useState, useCallback } from 'react';
import { Link, useParams } from 'react-router-dom';
import { GitBranch, GitPullRequest, RefreshCw, ExternalLink, ArrowLeft, Loader2, Shield } from 'lucide-react';
import { githubService } from '../services/githubService';
import { extractErrorMessage } from '../services/api';
import { useToast } from '../context/ToastContext';
import LoadingSpinner from '../components/LoadingSpinner';
import ErrorState from '../components/ErrorState';
import StatusBadge from '../components/StatusBadge';

export default function RepositoryDetailsPage() {
  const { repoId } = useParams();
  const [repo, setRepo] = useState(null);
  const [branches, setBranches] = useState([]);
  const [pulls, setPulls] = useState([]);
  const [loading, setLoading] = useState(true);
  const [syncingPrs, setSyncingPrs] = useState(false);
  const [error, setError] = useState('');
  const toast = useToast();

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [repoData, prData] = await Promise.all([
        githubService.getRepository(repoId),
        githubService.listRepoPullRequests(repoId),
      ]);
      setRepo(repoData);
      setPulls(prData || []);
      try {
        const branchData = await githubService.getBranches(repoId);
        setBranches(branchData || []);
      } catch {
        setBranches([]);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [repoId]);

  useEffect(() => {
    load();
  }, [load]);

  const handleSyncPrs = async () => {
    setSyncingPrs(true);
    try {
      const synced = await githubService.syncPullRequests(repoId, 'open');
      setPulls(synced || []);
      toast.success(`Synced ${synced.length} open Pull Requests`);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setSyncingPrs(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading repository details..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div>
        <Link to="/repositories" className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-indigo-600 mb-3">
          <ArrowLeft className="h-3.5 w-3.5" /> Back to Repositories
        </Link>
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">{repo.fullName}</h1>
            <p className="text-sm text-slate-500 dark:text-slate-400">{repo.description || 'No description'}</p>
          </div>
          <div className="flex gap-2">
            <a href={repo.htmlUrl} target="_blank" rel="noreferrer" className="btn-secondary">
              <ExternalLink className="h-4 w-4" /> GitHub
            </a>
            <button onClick={handleSyncPrs} disabled={syncingPrs} className="btn-primary">
              {syncingPrs ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
              Sync Open PRs
            </button>
          </div>
        </div>
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="card p-5 space-y-3">
          <h3 className="text-sm font-semibold text-slate-900 dark:text-white inline-flex items-center gap-2">
            <GitBranch className="h-4 w-4 text-indigo-500" /> Branches ({branches.length})
          </h3>
          {branches.length === 0 ? (
            <p className="text-xs text-slate-500">No branches retrieved.</p>
          ) : (
            <ul className="space-y-2 max-h-80 overflow-y-auto">
              {branches.map((b) => (
                <li key={b.name} className="flex items-center justify-between text-xs rounded-lg bg-slate-50 dark:bg-slate-800/60 px-3 py-2">
                  <span className="font-mono font-medium text-slate-800 dark:text-slate-200 truncate">{b.name}</span>
                  {b.isProtected && <Shield className="h-3.5 w-3.5 text-emerald-500 shrink-0" title="Protected branch" />}
                </li>
              ))}
            </ul>
          )}
        </div>

        <div className="lg:col-span-2 card overflow-hidden">
          <div className="px-5 py-4 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
            <h3 className="text-sm font-semibold text-slate-900 dark:text-white inline-flex items-center gap-2">
              <GitPullRequest className="h-4 w-4 text-indigo-500" /> Pull Requests ({pulls.length})
            </h3>
          </div>
          {pulls.length === 0 ? (
            <div className="p-8 text-center text-sm text-slate-500">
              No Pull Requests synced yet. Click &ldquo;Sync Open PRs&rdquo; to fetch from GitHub.
            </div>
          ) : (
            <div className="divide-y divide-slate-200 dark:divide-slate-800">
              {pulls.map((pr) => (
                <Link
                  key={pr.id}
                  to={`/pull-requests/${pr.id}`}
                  className="px-5 py-4 flex items-center justify-between gap-4 hover:bg-slate-50 dark:hover:bg-slate-800/40 transition-colors"
                >
                  <div className="min-w-0">
                    <div className="flex items-center gap-2">
                      <span className="text-xs font-mono font-semibold text-indigo-600 dark:text-indigo-400">#{pr.prNumber}</span>
                      <span className="text-sm font-medium text-slate-900 dark:text-white truncate">{pr.title}</span>
                    </div>
                    <p className="text-xs text-slate-500 mt-1">
                      {pr.headBranch} &rarr; {pr.baseBranch} &middot; by {pr.authorLogin || 'unknown'}
                    </p>
                  </div>
                  <div className="shrink-0">
                    {pr.latestReviewStatus ? (
                      <StatusBadge status={pr.latestReviewStatus} />
                    ) : (
                      <span className="text-xs text-slate-400">Not reviewed</span>
                    )}
                  </div>
                </Link>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
