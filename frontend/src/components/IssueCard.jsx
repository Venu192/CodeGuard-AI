import React, { useState } from 'react';
import { ChevronDown, ChevronUp, FileCode2, ShieldCheck, Copy, Check } from 'lucide-react';
import SeverityBadge from './SeverityBadge';
import CodeSnippet from './CodeSnippet';

export default function IssueCard({ issue, defaultOpen = false }) {
  const [open, setOpen] = useState(defaultOpen);
  const [copiedFix, setCopiedFix] = useState(false);

  const copyFix = async () => {
    if (!issue.suggestedCode) return;
    await navigator.clipboard.writeText(issue.suggestedCode);
    setCopiedFix(true);
    setTimeout(() => setCopiedFix(false), 1800);
  };

  return (
    <div className="card overflow-hidden">
      <button
        onClick={() => setOpen((v) => !v)}
        className="w-full px-5 py-4 flex items-start justify-between gap-4 text-left hover:bg-slate-50/70 dark:hover:bg-slate-800/40 transition-colors"
      >
        <div className="min-w-0 flex-1 space-y-1.5">
          <div className="flex flex-wrap items-center gap-2">
            <SeverityBadge severity={issue.severity} />
            <span className="rounded bg-slate-100 dark:bg-slate-800 px-2 py-0.5 text-[11px] font-medium text-slate-600 dark:text-slate-300">
              {issue.category?.replace('_', ' ')}
            </span>
            <span className="rounded bg-indigo-50 dark:bg-indigo-950/60 px-2 py-0.5 text-[11px] font-medium text-indigo-700 dark:text-indigo-300">
              {issue.sourceEngine}
            </span>
            {issue.lineVerified && (
              <span className="inline-flex items-center gap-1 text-[11px] text-emerald-700 dark:text-emerald-400">
                <ShieldCheck className="h-3.5 w-3.5" /> Verified line
              </span>
            )}
          </div>
          <h4 className="text-sm font-semibold text-slate-900 dark:text-white">{issue.title}</h4>
          <p className="inline-flex items-center gap-1.5 text-xs font-mono text-slate-500 dark:text-slate-400">
            <FileCode2 className="h-3.5 w-3.5" />
            {issue.fileName}
            {issue.lineNumber ? ` : line ${issue.lineNumber}` : ' (file-level)'}
          </p>
        </div>
        <div className="text-slate-400 mt-1 shrink-0">
          {open ? <ChevronUp className="h-5 w-5" /> : <ChevronDown className="h-5 w-5" />}
        </div>
      </button>

      {open && (
        <div className="border-t border-slate-200 dark:border-slate-800 p-5 space-y-4 bg-slate-50/40 dark:bg-slate-900/50">
          <div>
            <h5 className="text-xs font-semibold uppercase tracking-wider text-slate-500 mb-1">Description</h5>
            <p className="text-sm text-slate-700 dark:text-slate-300">{issue.description}</p>
          </div>
          <div className="grid md:grid-cols-2 gap-4">
            <div className="rounded-lg border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-3.5">
              <h5 className="text-xs font-semibold uppercase tracking-wider text-rose-600 dark:text-rose-400 mb-1">
                Why It Is a Problem
              </h5>
              <p className="text-sm text-slate-700 dark:text-slate-300">{issue.whyProblem}</p>
            </div>
            <div className="rounded-lg border border-slate-200 dark:border-slate-800 bg-white dark:bg-slate-900 p-3.5">
              <h5 className="text-xs font-semibold uppercase tracking-wider text-emerald-600 dark:text-emerald-400 mb-1">
                Recommended Solution
              </h5>
              <p className="text-sm text-slate-700 dark:text-slate-300">{issue.recommendedSolution}</p>
            </div>
          </div>
          {issue.originalCode && (
            <CodeSnippet code={issue.originalCode} title="Original Code" variant="issue" />
          )}
          {issue.suggestedCode && (
            <div className="space-y-2">
              <CodeSnippet code={issue.suggestedCode} title="Suggested Fix" variant="fix" />
              <button onClick={copyFix} className="btn-secondary text-xs py-1.5 px-3">
                {copiedFix ? <Check className="h-3.5 w-3.5 text-emerald-600" /> : <Copy className="h-3.5 w-3.5" />}
                {copiedFix ? 'Suggested Fix Copied' : 'Copy Suggested Fix'}
              </button>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
