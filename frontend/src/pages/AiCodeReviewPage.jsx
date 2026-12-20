import React, { useEffect, useState, useCallback, useMemo } from 'react';
import { Link, useParams, useNavigate } from 'react-router-dom';
import {
  Sparkles,
  Download,
  Send,
  ExternalLink,
  RefreshCw,
  Loader2,
  CheckCircle2,
  FileCode2,
} from 'lucide-react';
import { reviewService } from '../services/reviewService';
import { extractErrorMessage } from '../services/api';
import { useToast } from '../context/ToastContext';
import LoadingSpinner from '../components/LoadingSpinner';
import EmptyState from '../components/EmptyState';
import ErrorState from '../components/ErrorState';
import StatCard from '../components/StatCard';
import StatusBadge from '../components/StatusBadge';
import IssueCard from '../components/IssueCard';
import Modal from '../components/Modal';
import { downloadTextFile } from '../utils/exporters';
import { formatDateTime, formatDuration } from '../utils/formatters';

const FILTERS = ['ALL', 'CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];

export default function AiCodeReviewPage() {
  const { reviewId } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [reviewsList, setReviewsList] = useState([]);
  const [review, setReview] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [severityFilter, setSeverityFilter] = useState('ALL');
  const [fileFilter, setFileFilter] = useState('ALL');
  const [rerunning, setRerunning] = useState(false);

  // Publish modal state
  const [publishOpen, setPublishOpen] = useState(false);
  const [publishing, setPublishing] = useState(false);
  const [publishOpts, setPublishOpts] = useState({
    includeInlineComments: true,
    reviewEvent: 'COMMENT',
    customSummaryNote: '',
  });

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      if (reviewId) {
        const data = await reviewService.getReview(reviewId);
        setReview(data);
      } else {
        const list = await reviewService.listReviews();
        setReviewsList(list || []);
        setReview(null);
      }
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [reviewId]);

  useEffect(() => {
    load();
  }, [load]);

  const files = useMemo(() => {
    if (!review?.issues) return [];
    return Array.from(new Set(review.issues.map((i) => i.fileName)));
  }, [review]);

  const filteredIssues = useMemo(() => {
    if (!review?.issues) return [];
    return review.issues.filter((i) => {
      if (severityFilter !== 'ALL' && i.severity !== severityFilter) return false;
      if (fileFilter !== 'ALL' && i.fileName !== fileFilter) return false;
      return true;
    });
  }, [review, severityFilter, fileFilter]);

  const handleExport = async () => {
    try {
      const markdown = await reviewService.exportMarkdown(review.id);
      downloadTextFile(markdown, `code-review-pr-${review.prNumber}-${review.id}.md`);
      toast.success('Review report exported as Markdown');
    } catch (err) {
      toast.error(extractErrorMessage(err));
    }
  };

  const handleRerun = async () => {
    setRerunning(true);
    try {
      const next = await reviewService.startReview(review.pullRequestId, {});
      toast.success('Re-review completed!');
      navigate(`/reviews/${next.id}`);
    } catch (err) {
      toast.error(extractErrorMessage(err));
    } finally {
      setRerunning(false);
    }
  };

  const handlePublish = async () => {
    setPublishing(true);
    try {
      const res = await reviewService.publishReview(review.id, publishOpts);
      setPublishOpen(false);
      toast.success(res.message || 'Published to GitHub!');
      await load();
    } catch (err) {
      toast.error(extractErrorMessage(err, 'Failed to publish to GitHub.'));
    } finally {
      setPublishing(false);
    }
  };

  if (loading) return <LoadingSpinner label="Loading AI code review..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  // List view when no reviewId specified
  if (!reviewId) {
    return (
      <div className="space-y-6">
        <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
          <div>
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">AI Code Reviews</h1>
            <p className="text-sm text-slate-500 dark:text-slate-400">
              View detailed findings, export reports, and publish confirmed reviews to GitHub.
            </p>
          </div>
          <Link to="/pull-requests" className="btn-primary shrink-0">
            <Sparkles className="h-4 w-4" /> Start New Review
          </Link>
        </div>

        {reviewsList.length === 0 ? (
          <EmptyState
            icon={Sparkles}
            title="No AI reviews completed yet"
            description="Select any synced Pull Request and click 'Start AI Review'."
            action={<Link to="/pull-requests" className="btn-primary">Select Pull Request</Link>}
          />
        ) : (
          <div className="card divide-y divide-slate-200 dark:divide-slate-800 overflow-hidden">
            {reviewsList.map((r) => (
              <Link
                key={r.id}
                to={`/reviews/${r.id}`}
                className="px-5 py-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3 hover:bg-slate-50 dark:hover:bg-slate-800/40"
              >
                <div className="min-w-0">
                  <div className="flex items-center gap-2 flex-wrap">
                    <span className="font-mono text-xs font-semibold text-indigo-600 dark:text-indigo-400">
                      {r.repositoryFullName} #{r.prNumber}
                    </span>
                    <StatusBadge status={r.status} />
                    {r.demoMode && (
                      <span className="rounded bg-amber-100 text-amber-800 dark:bg-amber-950/60 dark:text-amber-300 px-1.5 py-0.5 text-[10px] font-semibold">
                        DEMO/STATIC
                      </span>
                    )}
                    {r.publishedToGithub && (
                      <span className="inline-flex items-center gap-1 text-[11px] text-emerald-600 font-medium">
                        <CheckCircle2 className="h-3.5 w-3.5" /> Published
                      </span>
                    )}
                  </div>
                  <p className="text-sm font-medium text-slate-900 dark:text-white mt-1 truncate">{r.prTitle}</p>
                  <p className="text-xs text-slate-500 mt-0.5">{formatDateTime(r.createdAt)} &middot; {r.filesAnalyzed} files</p>
                </div>
                <div className="flex items-center gap-3 text-xs shrink-0">
                  <span className="font-bold text-slate-900 dark:text-white">{r.totalIssues} issues</span>
                  {r.criticalCount > 0 && <span className="text-rose-600 font-semibold">{r.criticalCount}C</span>}
                  {r.highCount > 0 && <span className="text-orange-600 font-semibold">{r.highCount}H</span>}
                  {r.mediumCount > 0 && <span className="text-amber-600 font-semibold">{r.mediumCount}M</span>}
                  {r.lowCount > 0 && <span className="text-sky-600 font-semibold">{r.lowCount}L</span>}
                </div>
              </Link>
            ))}
          </div>
        )}
      </div>
    );
  }

  // Detailed review view
  return (
    <div className="space-y-6">
      <div className="flex flex-col lg:flex-row lg:items-start lg:justify-between gap-4">
        <div className="space-y-1">
          <div className="flex items-center gap-2 flex-wrap">
            <span className="font-mono text-xs font-semibold text-indigo-600 dark:text-indigo-400">
              {review.repositoryFullName} #{review.prNumber}
            </span>
            <StatusBadge status={review.status} />
            {review.demoMode && (
              <span className="rounded bg-amber-100 text-amber-800 dark:bg-amber-950/60 dark:text-amber-300 px-2 py-0.5 text-[11px] font-semibold">
                DEMO / STATIC MODE
              </span>
            )}
            {review.publishedToGithub && (
              <span className="inline-flex items-center gap-1 rounded bg-emerald-100 text-emerald-800 dark:bg-emerald-950/60 dark:text-emerald-300 px-2 py-0.5 text-[11px] font-semibold">
                <CheckCircle2 className="h-3.5 w-3.5" /> Published to GitHub
              </span>
            )}
          </div>
          <h1 className="text-2xl font-bold text-slate-900 dark:text-white">{review.prTitle}</h1>
          <p className="text-xs text-slate-500">
            Model: <span className="font-medium">{review.modelUsed || '—'}</span> &middot; Files: {review.filesAnalyzed} &middot;
            Duration: {formatDuration(review.durationMs)} &middot; Trigger: {review.triggerSource}
          </p>
        </div>

        <div className="flex flex-wrap gap-2 shrink-0">
          <button onClick={handleRerun} disabled={rerunning} className="btn-secondary">
            {rerunning ? <Loader2 className="h-4 w-4 animate-spin" /> : <RefreshCw className="h-4 w-4" />}
            Start Review
          </button>
          <button onClick={handleExport} className="btn-secondary">
            <Download className="h-4 w-4" /> Export Review Report
          </button>
          <button onClick={() => setPublishOpen(true)} disabled={review.status !== 'COMPLETED'} className="btn-primary">
            <Send className="h-4 w-4" /> Publish to GitHub
          </button>
          {review.prHtmlUrl && (
            <a href={review.prHtmlUrl} target="_blank" rel="noreferrer" className="btn-secondary">
              <ExternalLink className="h-4 w-4" />
            </a>
          )}
        </div>
      </div>

      <div className="grid grid-cols-2 sm:grid-cols-5 gap-3">
        <StatCard title="Total" value={review.totalIssues} accent="slate" />
        <StatCard title="Critical" value={review.criticalCount} accent="rose" />
        <StatCard title="High" value={review.highCount} accent="orange" />
        <StatCard title="Medium" value={review.mediumCount} accent="amber" />
        <StatCard title="Low" value={review.lowCount} accent="sky" />
      </div>

      <div className="card p-5 space-y-2">
        <h2 className="text-sm font-semibold text-slate-900 dark:text-white">Overall Review Summary</h2>
        <p className="text-sm text-slate-700 dark:text-slate-300 leading-relaxed">
          {review.overallSummary || 'No summary generated.'}
        </p>
      </div>

      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
        <div className="flex flex-wrap gap-1.5">
          {FILTERS.map((f) => (
            <button
              key={f}
              onClick={() => setSeverityFilter(f)}
              className={`rounded-lg px-3 py-1.5 text-xs font-semibold transition-colors ${
                severityFilter === f
                  ? 'bg-indigo-600 text-white'
                  : 'bg-white dark:bg-slate-900 border border-slate-200 dark:border-slate-700 text-slate-600 dark:text-slate-300 hover:bg-slate-100'
              }`}
            >
              {f === 'ALL' ? `All issues (${review.totalIssues})` : f}
            </button>
          ))}
        </div>

        {files.length > 0 && (
          <div className="flex items-center gap-2">
            <FileCode2 className="h-4 w-4 text-slate-400" />
            <select
              className="input-field py-1.5 text-xs max-w-xs"
              value={fileFilter}
              onChange={(e) => setFileFilter(e.target.value)}
            >
              <option value="ALL">All files ({files.length})</option>
              {files.map((f) => (
                <option key={f} value={f}>{f}</option>
              ))}
            </select>
          </div>
        )}
      </div>

      {filteredIssues.length === 0 ? (
        <EmptyState
          title="No matching issues"
          description="No findings match the active severity or file filter."
        />
      ) : (
        <div className="space-y-3">
          {filteredIssues.map((issue, idx) => (
            <IssueCard key={issue.id || idx} issue={issue} defaultOpen={idx === 0} />
          ))}
        </div>
      )}

      <Modal open={publishOpen} onClose={() => setPublishOpen(false)} title="Confirm GitHub Review Publish">
        <div className="space-y-4">
          <p className="text-sm text-slate-600 dark:text-slate-300">
            This will post the AI review summary (and verified inline comments if enabled) directly to{' '}
            <strong>{review.repositoryFullName} #{review.prNumber}</strong>.
          </p>
          <div>
            <label className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1">Review Event</label>
            <select
              className="input-field"
              value={publishOpts.reviewEvent}
              onChange={(e) => setPublishOpts({ ...publishOpts, reviewEvent: e.target.value })}
            >
              <option value="COMMENT">COMMENT (Neutral feedback)</option>
              <option value="REQUEST_CHANGES">REQUEST_CHANGES</option>
              <option value="APPROVE">APPROVE</option>
            </select>
          </div>
          <label className="flex items-center gap-2 text-sm text-slate-700 dark:text-slate-300 cursor-pointer">
            <input
              type="checkbox"
              checked={publishOpts.includeInlineComments}
              onChange={(e) => setPublishOpts({ ...publishOpts, includeInlineComments: e.target.checked })}
              className="rounded border-slate-300 text-indigo-600"
            />
            Include inline comments on verified diff lines
          </label>
          <div>
            <label className="block text-xs font-medium text-slate-700 dark:text-slate-300 mb-1">
              Optional Note
            </label>
            <textarea
              rows={3}
              className="input-field"
              placeholder="Add an optional message at the top of the PR review summary..."
              value={publishOpts.customSummaryNote}
              onChange={(e) => setPublishOpts({ ...publishOpts, customSummaryNote: e.target.value })}
            />
          </div>
          <div className="flex justify-end gap-2 pt-2">
            <button onClick={() => setPublishOpen(false)} className="btn-secondary">Cancel</button>
            <button onClick={handlePublish} disabled={publishing} className="btn-primary">
              {publishing ? <Loader2 className="h-4 w-4 animate-spin" /> : <Send className="h-4 w-4" />}
              {publishing ? 'Publishing...' : 'Confirm & Publish'}
            </button>
          </div>
        </div>
      </Modal>
    </div>
  );
}
