import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import {
  FolderGit2,
  GitPullRequest,
  Bug,
  ShieldAlert,
  AlertTriangle,
  AlertCircle,
  Info,
  Github,
  ArrowRight,
} from 'lucide-react';
import { dashboardService } from '../services/dashboardService';
import { extractErrorMessage } from '../services/api';
import StatCard from '../components/StatCard';
import ActivityChart from '../components/ActivityChart';
import SeverityPieChart from '../components/SeverityPieChart';
import StatusBadge from '../components/StatusBadge';
import LoadingSpinner from '../components/LoadingSpinner';
import ErrorState from '../components/ErrorState';
import { formatRelative } from '../utils/formatters';
import { useAuth } from '../context/AuthContext';

const demoStats = {
  totalRepositories: 0,
  totalPullRequestsReviewed: 0,
  totalIssuesDetected: 0,
  criticalIssues: 0,
  highIssues: 0,
  mediumIssues: 0,
  lowIssues: 0,
  githubConnected: false,
  githubUsername: null,
  recentReviews: [],
  activityChart: [],
};

export default function DashboardPage() {
  const [stats, setStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { isDemoMode } = useAuth();

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    if (isDemoMode) {
      setStats(demoStats);
      setLoading(false);
      return;
    }
    try {
      const data = await dashboardService.getStats();
      setStats(data);
    } catch (err) {
      setError(extractErrorMessage(err, 'Unable to load dashboard stats.'));
    } finally {
      setLoading(false);
    }
  }, [isDemoMode]);

  useEffect(() => {
    load();
  }, [load]);

  if (loading) return <LoadingSpinner label="Loading dashboard..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Dashboard</h1>
          <p className="text-sm text-slate-500 dark:text-slate-400">
            Overview of connected repositories, AI Pull Request reviews, and detected issues.
          </p>
        </div>
        {!stats.githubConnected && (
          <Link to="/connect-github" className="btn-primary shrink-0">
            <Github className="h-4 w-4" />
            Connect GitHub
          </Link>
        )}
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-4">
        <StatCard
          title="Connected Repositories"
          value={stats.totalRepositories}
          subtitle={stats.githubConnected ? `Linked: @${stats.githubUsername}` : 'GitHub not connected'}
          icon={FolderGit2}
          accent="indigo"
        />
        <StatCard
          title="Pull Requests Reviewed"
          value={stats.totalPullRequestsReviewed}
          subtitle="Completed AI reviews"
          icon={GitPullRequest}
          accent="emerald"
        />
        <StatCard
          title="Total Issues Detected"
          value={stats.totalIssuesDetected}
          subtitle="Across all completed reviews"
          icon={Bug}
          accent="slate"
        />
      </div>

      <div className="grid grid-cols-2 lg:grid-cols-4 gap-4">
        <StatCard title="Critical" value={stats.criticalIssues} icon={ShieldAlert} accent="rose" />
        <StatCard title="High Severity" value={stats.highIssues} icon={AlertTriangle} accent="orange" />
        <StatCard title="Medium Severity" value={stats.mediumIssues} icon={AlertCircle} accent="amber" />
        <StatCard title="Low Severity" value={stats.lowIssues} icon={Info} accent="sky" />
      </div>

      <div className="grid lg:grid-cols-3 gap-6">
        <div className="lg:col-span-2">
          <ActivityChart data={stats.activityChart} />
        </div>
        <div>
          <SeverityPieChart
            critical={stats.criticalIssues}
            high={stats.highIssues}
            medium={stats.mediumIssues}
            low={stats.lowIssues}
          />
        </div>
      </div>

      <div className="card overflow-hidden">
        <div className="px-5 py-4 border-b border-slate-200 dark:border-slate-800 flex items-center justify-between">
          <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Recent Code Reviews</h3>
          <Link to="/reviews" className="text-xs font-medium text-indigo-600 hover:underline dark:text-indigo-400 inline-flex items-center gap-1">
            View all <ArrowRight className="h-3.5 w-3.5" />
          </Link>
        </div>

        {!stats.recentReviews?.length ? (
          <div className="p-8 text-center text-sm text-slate-500 dark:text-slate-400">
            No code reviews yet. Connect GitHub, sync a repository, and start an AI review on any Pull Request.
          </div>
        ) : (
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-slate-800/50 text-xs uppercase text-slate-500 dark:text-slate-400">
                <tr>
                  <th className="px-5 py-3 text-left font-medium">Repository / PR</th>
                  <th className="px-5 py-3 text-left font-medium">Status</th>
                  <th className="px-5 py-3 text-left font-medium">Issues</th>
                  <th className="px-5 py-3 text-left font-medium">Model</th>
                  <th className="px-5 py-3 text-right font-medium">Time</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                {stats.recentReviews.map((review) => (
                  <tr key={review.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/30">
                    <td className="px-5 py-3.5">
                      <Link
                        to={`/reviews/${review.id}`}
                        className="font-medium text-slate-900 dark:text-white hover:text-indigo-600 dark:hover:text-indigo-400"
                      >
                        {review.repositoryFullName} #{review.prNumber}
                      </Link>
                      <p className="text-xs text-slate-500 truncate max-w-xs">{review.prTitle}</p>
                    </td>
                    <td className="px-5 py-3.5">
                      <StatusBadge status={review.status} />
                    </td>
                    <td className="px-5 py-3.5 text-xs">
                      <span className="font-semibold text-slate-900 dark:text-white">{review.totalIssues}</span>
                      {review.criticalCount > 0 && (
                        <span className="ml-2 text-rose-600 font-medium">{review.criticalCount} crit</span>
                      )}
                    </td>
                    <td className="px-5 py-3.5 text-xs text-slate-500">
                      {review.demoMode ? 'Demo/Static' : review.modelUsed || '—'}
                    </td>
                    <td className="px-5 py-3.5 text-right text-xs text-slate-500">
                      {formatRelative(review.createdAt)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
