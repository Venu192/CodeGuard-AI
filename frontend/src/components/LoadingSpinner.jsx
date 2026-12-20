import React from 'react';
import { Loader2 } from 'lucide-react';

export default function LoadingSpinner({ label = 'Loading...', fullScreen = false }) {
  const content = (
    <div className="flex flex-col items-center justify-center gap-3 py-12 text-slate-500 dark:text-slate-400">
      <Loader2 className="h-7 w-7 animate-spin text-indigo-600 dark:text-indigo-400" />
      <span className="text-sm font-medium">{label}</span>
    </div>
  );
  if (fullScreen) {
    return <div className="min-h-screen flex items-center justify-center bg-slate-50 dark:bg-slate-950">{content}</div>;
  }
  return content;
}
