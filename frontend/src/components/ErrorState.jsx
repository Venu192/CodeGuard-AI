import React from 'react';
import { AlertTriangle } from 'lucide-react';

export default function ErrorState({ message = 'Failed to load data.', onRetry }) {
  return (
    <div className="card p-8 border-rose-200 dark:border-rose-900/60 bg-rose-50/50 dark:bg-rose-950/20 flex flex-col items-center text-center">
      <AlertTriangle className="h-8 w-8 text-rose-500 mb-3" />
      <p className="text-sm font-medium text-rose-800 dark:text-rose-200">{message}</p>
      {onRetry && (
        <button onClick={onRetry} className="btn-secondary mt-4">
          Try Again
        </button>
      )}
    </div>
  );
}
