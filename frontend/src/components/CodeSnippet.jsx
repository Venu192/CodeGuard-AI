import React, { useState } from 'react';
import { Copy, Check } from 'lucide-react';

export default function CodeSnippet({ code, title = 'Code', variant = 'neutral' }) {
  const [copied, setCopied] = useState(false);
  if (!code) return null;

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(code);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // ignore clipboard errors
    }
  };

  const borderCls =
    variant === 'fix'
      ? 'border-emerald-200 dark:border-emerald-900/60'
      : variant === 'issue'
      ? 'border-rose-200 dark:border-rose-900/60'
      : 'border-slate-200 dark:border-slate-700';

  const headerCls =
    variant === 'fix'
      ? 'bg-emerald-50 text-emerald-800 dark:bg-emerald-950/60 dark:text-emerald-300'
      : variant === 'issue'
      ? 'bg-rose-50 text-rose-800 dark:bg-rose-950/60 dark:text-rose-300'
      : 'bg-slate-100 text-slate-700 dark:bg-slate-800 dark:text-slate-300';

  return (
    <div className={`rounded-lg border ${borderCls} overflow-hidden`}>
      <div className={`flex items-center justify-between px-3 py-1.5 text-xs font-medium ${headerCls}`}>
        <span>{title}</span>
        <button
          onClick={handleCopy}
          className="inline-flex items-center gap-1 hover:opacity-80"
          title="Copy code"
        >
          {copied ? <Check className="h-3.5 w-3.5" /> : <Copy className="h-3.5 w-3.5" />}
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <pre className="p-3 text-xs font-mono overflow-x-auto bg-slate-950 text-slate-100 leading-relaxed">
        <code>{code}</code>
      </pre>
    </div>
  );
}
