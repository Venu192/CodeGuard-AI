import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider } from './context/AuthContext';
import { ThemeProvider } from './context/ThemeContext';
import { ToastProvider } from './context/ToastContext';
import ProtectedRoute from './components/ProtectedRoute';
import ToastContainer from './components/ToastContainer';
import AppLayout from './layouts/AppLayout';

import LoginPage from './pages/LoginPage';
import RegisterPage from './pages/RegisterPage';
import DashboardPage from './pages/DashboardPage';
import ConnectGithubPage from './pages/ConnectGithubPage';
import RepositoriesPage from './pages/RepositoriesPage';
import RepositoryDetailsPage from './pages/RepositoryDetailsPage';
import PullRequestsPage from './pages/PullRequestsPage';
import PullRequestDetailsPage from './pages/PullRequestDetailsPage';
import AiCodeReviewPage from './pages/AiCodeReviewPage';
import ReviewHistoryPage from './pages/ReviewHistoryPage';
import SettingsPage from './pages/SettingsPage';
import ProfilePage from './pages/ProfilePage';

export default function App() {
  return (
    <ThemeProvider>
      <ToastProvider>
        <AuthProvider>
          <BrowserRouter>
            <Routes>
              <Route path="/login" element={<LoginPage />} />
              <Route path="/register" element={<RegisterPage />} />

              <Route
                path="/"
                element={
                  <ProtectedRoute>
                    <AppLayout />
                  </ProtectedRoute>
                }
              >
                <Route index element={<Navigate to="/dashboard" replace />} />
                <Route path="dashboard" element={<DashboardPage />} />
                <Route path="connect-github" element={<ConnectGithubPage />} />
                <Route path="repositories" element={<RepositoriesPage />} />
                <Route path="repositories/:repoId" element={<RepositoryDetailsPage />} />
                <Route path="pull-requests" element={<PullRequestsPage />} />
                <Route path="pull-requests/:prId" element={<PullRequestDetailsPage />} />
                <Route path="reviews" element={<AiCodeReviewPage />} />
                <Route path="reviews/:reviewId" element={<AiCodeReviewPage />} />
                <Route path="history" element={<ReviewHistoryPage />} />
                <Route path="settings" element={<SettingsPage />} />
                <Route path="profile" element={<ProfilePage />} />
              </Route>

              <Route path="*" element={<Navigate to="/dashboard" replace />} />
            </Routes>
            <ToastContainer />
          </BrowserRouter>
        </AuthProvider>
      </ToastProvider>
    </ThemeProvider>
  );
}
