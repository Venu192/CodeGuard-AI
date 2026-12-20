import React from 'react';

export default function DiffViewer({ patch }) {
  if (!patch) {
    return (
      <div className="p-4 text-xs text-slate-500 dark:text-slate-400 italic">
        No textual diff available for this file (binary or too large).
      </div>
    );
  }

  const lines = patch.split('\n');
  return (
    <div className="overflow-x-auto bg-slate-950 text-slate-100 font-mono text-xs leading-5">
      {lines.map((line, idx) => {
        let cls = 'text-slate-300';
        let bg = '';
        if (line.startsWith('@@')) {
          cls = 'text-sky-300 font-semibold';
          bg = 'bg-sky-950/50';
        } else if (line.startsWith('+') && !line.startsWith('+++')) {
          cls = 'text-emerald-200';
          bg = 'bg-emerald-950/60';
        } else if (line.startsWith('-') && !line.startsWith('---')) {
          cls = 'text-rose-200';
          bg = 'bg-rose-950/60';
        }
        return (
          <div key={idx} className={`px-3 py-0.5 whitespace-pre ${bg} ${cls}`}>
            {line || ' '}
          </div>
        );
      })}
    </div>
  );
}
