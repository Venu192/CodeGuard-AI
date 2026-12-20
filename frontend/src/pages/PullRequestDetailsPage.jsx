import React, { useEffect, useState, useCallback } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { Sparkles, ExternalLink, ArrowLeft, FileCode2, Loader2 } from 'lucide-react';
import { githubService } from '../services/githubService';
import { reviewService } from '../services/reviewService';
import { extractErrorMessage } from '../services/api';
import { useToast } from '../context/ToastContext';
import LoadingSpinner from '../components/LoadingSpinner';
import ErrorState from '../components/ErrorState';
import DiffViewer from '../components/DiffViewer';

export default function PullRequestDetailsPage() {
  const { prId } = useParams();
  const navigate = useNavigate();
  const toast = useToast();

  const [pr, setPr] = useState(null);
  const [files, setFiles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [reviewing, setReviewing] = useState(false);
  const [error, setError] = useState('');
  const [customInstructions, setCustomInstructions] = useState('');
  const [forceDemoMode, setForceDemoMode] = useState(false);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try {
      const [prData, filesData] = await Promise.all([
        githubService.getPullRequest(prId),
        githubService.getPullRequestFiles(prId),
      ]);
      setPr(prData);
      setFiles(filesData || []);
    } catch (err) {
      setError(extractErrorMessage(err));
    } finally {
      setLoading(false);
    }
  }, [prId]);

  useEffect(() => {
    load();
  }, [load]);

  const handleStartReview = async () => {
    setReviewing(true);
    try {
      const review = await reviewService.startReview(prId, {
        forceDemoMode,
        customInstructions: customInstructions.trim() || undefined,
      });
      toast.success(`Review complete! Found ${review.totalIssues} issue(s).`);
      navigate(`/reviews/${review.id}`);
    } catch (err) {
      toast.error(extractErrorMessage(err, 'AI review failed.'));
    } finally {
      setReviewing(false);
    }
  };

  if (loading) return <LoadingSpinner label="Fetching Pull Request & changed files..." />;
  if (error) return <ErrorState message={error} onRetry={load} />;

  return (
    <div className="space-y-6">
      <div>
        <Link to="/pull-requests" className="inline-flex items-center gap-1.5 text-xs font-medium text-slate-500 hover:text-indigo-600 mb-3">
          <ArrowLeft className="h-3.5 w-3.5" /> Back to Pull Requests
        </Link>

        <div className="flex flex-col lg:flex-row lg:items-start lg:justify-between gap-4">
          <div className="space-y-1">
            <p className="text-xs font-mono font-semibold text-indigo-600 dark:text-indigo-400">
              {pr.repositoryFullName} #{pr.prNumber}
            </p>
            <h1 className="text-2xl font-bold text-slate-900 dark:text-white">{pr.title}</h1>
            <p className="text-xs text-slate-500">
              {pr.headBranch} &rarr; {pr.baseBranch} &middot; by {pr.authorLogin || 'unknown'} &middot;{' '}
              <span className="text-emerald-600 font-medium">+{pr.additions}</span>{' '}
              <span className="text-rose-600 font-medium">-{pr.deletions}</span> &middot; {files.length} changed file(s)
            </p>
          </div>
          <div className="flex flex-wrap gap-2 shrink-0">
            {pr.htmlUrl && (
              <a href={pr.htmlUrl} target="_blank" rel="noreferrer" className="btn-secondary">
                <ExternalLink className="h-4 w-4" /> View on GitHub
              </a>
            )}
            {pr.latestReviewId && (
              <Link to={`/reviews/${pr.latestReviewId}`} className="btn-secondary">
                View Latest Review
              </Link>
            )}
            <button onClick={handleStartReview} disabled={reviewing} className="btn-primary">
              {reviewing ? <Loader2 className="h-4 w-4 animate-spin" /> : <Sparkles className="h-4 w-4" />}
              {reviewing ? 'Analyzing PR...' : 'Start AI Review'}
            </button>
          </div>
        </div>
      </div>

      <div className="card p-4 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <label className="text-xs font-semibold text-slate-700 dark:text-slate-300">
            Optional Custom AI Review Instructions
          </label>
          <label className="inline-flex items-center gap-2 text-xs text-slate-600 dark:text-slate-400 cursor-pointer">
            <input
              type="checkbox"
              checked={forceDemoMode}
              onChange={(e) => setForceDemoMode(e.target.checked)}
              className="rounded border-slate-300 text-indigo-600 focus:ring-indigo-500"
            />
            Run static/demo mode (skip Claude call)
          </label>
        </div>
        <input
          className="input-field"
          placeholder="e.g., Focus strictly on Spring Security authorization checks and JPA N+1 queries..."
          value={customInstructions}
          onChange={(e) => setCustomInstructions(e.target.value)}
        />
      </div>

      <div className="space-y-4">
        <h2 className="text-sm font-semibold text-slate-900 dark:text-white inline-flex items-center gap-2">
          <FileCode2 className="h-4 w-4 text-indigo-500" /> Changed Files ({files.length})
        </h2>
        {files.map((file) => (
          <div key={file.filename} className="card overflow-hidden">
            <div className="px-4 py-2.5 bg-slate-100 dark:bg-slate-800/80 border-b border-slate-200 dark:border-slate-700 flex items-center justify-between gap-2 text-xs">
              <span className="font-mono font-medium text-slate-900 dark:text-white truncate">{file.filename}</span>
              <span className="shrink-0 space-x-2">
                <span className="uppercase text-[10px] text-slate-500">{file.status}</span>
                <span className="text-emerald-600 font-semibold">+{file.additions}</span>
                <span className="text-rose-600 font-semibold">-{file.deletions}</span>
              </span>
            </div>
            <DiffViewer patch={file.patch} />
          </div>
        ))}
      </div>
    </div>
  );
}
