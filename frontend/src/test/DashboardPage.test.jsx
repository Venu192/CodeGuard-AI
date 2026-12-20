import React from 'react';
import { render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { describe, it, expect, vi } from 'vitest';
import DashboardPage from '../pages/DashboardPage';
import { dashboardService } from '../services/dashboardService';

const { mockIsDemoMode } = vi.hoisted(() => ({ mockIsDemoMode: vi.fn(() => false) }));

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({ isDemoMode: mockIsDemoMode() }),
}));

vi.mock('../services/dashboardService', () => ({
  dashboardService: {
    getStats: vi.fn().mockResolvedValue({
      totalRepositories: 3,
      totalPullRequestsReviewed: 12,
      totalIssuesDetected: 18,
      criticalIssues: 2,
      highIssues: 5,
      mediumIssues: 7,
      lowIssues: 4,
      githubConnected: true,
      githubUsername: 'octocat',
      recentReviews: [],
      activityChart: [{ date: 'Dec 18', reviews: 2, issues: 5 }],
    }),
  },
}));

describe('DashboardPage', () => {
  it('renders KPI counts from dashboard API', async () => {
    mockIsDemoMode.mockReturnValue(false);
    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Connected Repositories')).toBeInTheDocument();
      expect(screen.getByText('3')).toBeInTheDocument();
      expect(screen.getByText('12')).toBeInTheDocument();
      expect(screen.getByText('18')).toBeInTheDocument();
    });
  });

  it('renders local dashboard stats without calling the API in Demo Mode', async () => {
    dashboardService.getStats.mockClear();
    mockIsDemoMode.mockReturnValue(true);
    render(
      <MemoryRouter>
        <DashboardPage />
      </MemoryRouter>
    );

    await waitFor(() => {
      expect(screen.getByText('Connected Repositories')).toBeInTheDocument();
      expect(screen.getAllByText('0')).toHaveLength(7);
    });
    expect(dashboardService.getStats).not.toHaveBeenCalled();
  });
});
