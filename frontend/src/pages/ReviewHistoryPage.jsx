import React, { useEffect, useState, useCallback } from 'react';
import { Link } from 'react-router-dom';
import { History } from 'lucide-react';
import { reviewService } from '../services/reviewService';
import { extractErrorMessage } from '../services/api';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import StatusBadge from '../components/StatusBadge';
import { formatDateTime } from '../utils/formatters';

export default function ReviewHistoryPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const data = await reviewService.getHistory();
      setItems(data || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  if (loading) return <LoadingSpinner label="Loading review history..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold text-slate-900 dark:text-white">Review History</h1>
        <p className="text-sm text-slate-500 dark:text-slate-400">
          Audit log of AI code reviews executed and published to GitHub.
        </p>
      </div>

      {items.length === 0 ? (
        <EmptyState
          icon={History}
          title="No history yet"
          description="Your review runs and GitHub publish actions will appear here automatically."
        />
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead className="bg-slate-50 dark:bg-slate-800/50 text-xs uppercase text-slate-500 dark:text-slate-400">
                <tr>
                  <th className="px-5 py-3 text-left font-medium">Action</th>
                  <th className="px-5 py-3 text-left font-medium">Repository / PR</th>
                  <th className="px-5 py-3 text-left font-medium">Status</th>
                  <th className="px-5 py-3 text-left font-medium">Issues</th>
                  <th className="px-5 py-3 text-left font-medium">Details</th>
                  <th className="px-5 py-3 text-right font-medium">Timestamp</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-200 dark:divide-slate-800">
                {items.map((item) => (
                  <tr key={item.id} className="hover:bg-slate-50/70 dark:hover:bg-slate-800/30">
                    <td className="px-5 py-3.5 text-xs font-semibold text-slate-800 dark:text-slate-200">
                      {item.action?.replaceAll('_', ' ')}
                    </td>
                    <td className="px-5 py-3.5">
                      {item.codeReviewId ? (
                        <Link
                          to={`/reviews/${item.codeReviewId}`}
                          className="font-mono text-xs text-indigo-600 dark:text-indigo-400 hover:underline"
                        >
                          {item.repositoryName} #{item.prNumber}
                        </Link>
                      ) : (
                        <span className="font-mono text-xs text-slate-600">{item.repositoryName} #{item.prNumber}</span>
                      )}
                    </td>
                    <td className="px-5 py-3.5"><StatusBadge status={item.status} /></td>
                    <td className="px-5 py-3.5 text-xs font-medium">{item.totalIssues}</td>
                    <td className="px-5 py-3.5 text-xs text-slate-500 max-w-xs truncate">{item.details || '—'}</td>
                    <td className="px-5 py-3.5 text-right text-xs text-slate-500 whitespace-nowrap">
                      {formatDateTime(item.createdAt)}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
