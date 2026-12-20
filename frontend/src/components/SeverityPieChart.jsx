import React from 'react';
import { ResponsiveContainer, PieChart, Pie, Cell, Tooltip, Legend } from 'recharts';

const COLORS = ['#e11d48', '#ea580c', '#d97706', '#0284c7'];

export default function SeverityPieChart({ critical = 0, high = 0, medium = 0, low = 0 }) {
  const data = [
    { name: 'Critical', value: Number(critical) },
    { name: 'High', value: Number(high) },
    { name: 'Medium', value: Number(medium) },
    { name: 'Low', value: Number(low) },
  ].filter((d) => d.value > 0);

  return (
    <div className="card p-5">
      <div className="mb-4">
        <h3 className="text-sm font-semibold text-slate-900 dark:text-white">Severity Distribution</h3>
        <p className="text-xs text-slate-500 dark:text-slate-400">Breakdown across all completed reviews</p>
      </div>
      {data.length === 0 ? (
        <div className="h-64 flex items-center justify-center text-sm text-slate-400">
          No issues recorded yet
        </div>
      ) : (
        <div className="h-64 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <Pie data={data} cx="50%" cy="48%" innerRadius={55} outerRadius={85} paddingAngle={3} dataKey="value">
                {data.map((entry) => {
                  const idx = ['Critical', 'High', 'Medium', 'Low'].indexOf(entry.name);
                  return <Cell key={entry.name} fill={COLORS[idx] || '#64748b'} />;
                })}
              </Pie>
              <Tooltip />
              <Legend wrapperStyle={{ fontSize: 12 }} />
            </PieChart>
          </ResponsiveContainer>
        </div>
      )}
    </div>
  );
}
