import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { GitPullRequest, Search, ArrowRight } from 'lucide-react';
import { githubService } from '../services/githubService';
import { extractErrorMessage } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import StatusBadge from '../components/StatusBadge';

export default function PullRequestsPage() {
  const [pulls, setPulls] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [query, setQuery] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await githubService.listAllPullRequests();
      setPulls(data || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  const filtered = pulls.filter(
    (p) =>
      p.title?.toLowerCase().includes(query.toLowerCase()) ||
      p.repositoryFullName?.toLowerCase().includes(query.toLowerCase()) ||
      String(p.prNumber).includes(query)
  );

  if (loading) return <LoadingSpinner label="Loading Pull Requests..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Pull Requests</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          All synced Pull Requests across your connected GitHub repositories.
        </p>
      </div>

      {pulls.length > 0 && (
        <div className="relative max-w-md">
          <Search className="h-4 w-4 text-slate-400 absolute left-3 top-1/2 -translate-y-1/2" />
          <input
            className="input-field pl-9"
            placeholder="Search by repository, PR number, or title..."
            value={query}
            onChange={(e) => setQuery(e.target.value)}
          />
        </div>
      )}

      {filtered.length === 0 ? (
        <EmptyState
          icon={GitPullRequest}
          title="No Pull Requests synced yet"
          description="Open a repository and click 'Sync Open PRs' to inspect code diffs and run AI reviews."
          action={
            <Link to="/repositories" className="btn-primary">
              Browse Repositories
            </Link>
          }
        />
      ) : (
        <div className="card divide-y divide-slate-200 dark:divide-slate-800 overflow-hidden">
          {filtered.map((pr) => (
            <Link
              key={pr.id}
              to={`/pull-requests/${pr.id}`}
              className="px-5 py-4 flex items-center justify-between gap-4 hover:bg-slate-50 dark:hover:bg-slate-800/40 transition-colors"
            >
              <div className="min-w-0">
                <div className="flex items-center gap-2 flex-wrap">
                  <span className="text-xs font-mono text-indigo-600 dark:text-indigo-400 font-semibold">
                    {pr.repositoryFullName} #{pr.prNumber}
                  </span>
                  <span className="rounded bg-emerald-50 text-emerald-700 dark:bg-emerald-950/60 dark:text-emerald-300 px-1.5 py-0.5 text-[10px] font-semibold uppercase">
                    {pr.state}
                  </span>
                </div>
                <p className="text-sm font-medium text-slate-900 dark:text-white mt-0.5 truncate">{pr.title}</p>
                <p className="text-xs text-slate-500 mt-1">
                  {pr.headBranch} &rarr; {pr.baseBranch} &middot; +{pr.additions} -{pr.deletions} &middot; {pr.changedFiles} files
                </p>
              </div>
              <div className="flex items-center gap-3 shrink-0">
                {pr.latestReviewStatus && <StatusBadge status={pr.latestReviewStatus} />}
                <ArrowRight className="h-4 w-4 text-slate-400" />
              </div>
            </Link>
          ))}
        </div>
      )}
    </div>
  );
}
