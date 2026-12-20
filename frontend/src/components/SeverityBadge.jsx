import React from 'react';
import { SEVERITY_STYLES } from '../utils/constants';

export default function SeverityBadge({ severity }) {
  const key = (severity || 'LOW').toUpperCase();
  const style = SEVERITY_STYLES[key] || SEVERITY_STYLES.LOW;
  return (
    <span className={`inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-semibold ${style.badge}`}>
      <span className={`h-1.5 w-1.5 rounded-full ${style.dot}`} />
      {key}
    </span>
  );
}
