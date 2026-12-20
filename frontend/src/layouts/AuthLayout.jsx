import React from 'react';
import { ShieldCheck, GitPullRequest, Sparkles } from 'lucide-react';

export default function AuthLayout({ children }) {
  return (
    <div className="min-h-screen grid lg:grid-cols-2 bg-slate-50 dark:bg-slate-950">
      <div className="hidden lg:flex flex-col justify-between bg-indigo-950 text-white p-12 relative overflow-hidden">
        <div className="flex items-center gap-3">
          <div className="h-10 w-10 rounded-xl bg-indigo-500 flex items-center justify-center">
            <ShieldCheck className="h-6 w-6 text-white" />
          </div>
          <span className="text-xl font-semibold tracking-tight">CodeGuard AI</span>
        </div>

        <div className="space-y-6 max-w-md">
          <h1 className="text-4xl font-bold leading-tight">
            Ship safer Pull Requests with AI-powered reviews.
          </h1>
          <p className="text-indigo-200 text-base leading-relaxed">
            Automatically analyze GitHub diffs for security vulnerabilities, SQL injection, logic bugs,
            N+1 queries, and maintainability issues — grounded strictly in real changed lines.
          </p>
          <div className="space-y-3 pt-2 text-sm text-indigo-100">
            <div className="flex items-center gap-3">
              <GitPullRequest className="h-5 w-5 text-indigo-400" />
              <span>GitHub REST API & signed webhook integration</span>
            </div>
            <div className="flex items-center gap-3">
              <Sparkles className="h-5 w-5 text-indigo-400" />
              <span>Spring AI + Anthropic Claude & JavaParser static analysis</span>
            </div>
            <div className="flex items-center gap-3">
              <ShieldCheck className="h-5 w-5 text-indigo-400" />
              <span>Encrypted token storage & human-confirmed publishing</span>
            </div>
          </div>
        </div>

        <p className="text-xs text-indigo-300/80">
          PostgreSQL &middot; Spring Boot 3 &middot; Spring AI &middot; React
        </p>
      </div>

      <div className="flex items-center justify-center p-6 sm:p-12">
        <div className="w-full max-w-md">{children}</div>
      </div>
    </div>
  );
}
