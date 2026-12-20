import React from 'react';
import { STATUS_STYLES } from '../utils/constants';

export default function StatusBadge({ status }) {
  const key = (status || 'PENDING').toUpperCase();
  const cls = STATUS_STYLES[key] || STATUS_STYLES.PENDING;
  return (
    <span className={`inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-medium ${cls}`}>
      {key.replace('_', ' ')}
    </span>
  );
}
