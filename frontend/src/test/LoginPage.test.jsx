import React from 'react';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import { MemoryRouter, Route, Routes, useLocation } from 'react-router-dom';
import { describe, it, expect, vi } from 'vitest';
import LoginPage from '../pages/LoginPage';
import { ToastProvider } from '../context/ToastContext';

const mockLoginDemo = vi.fn();

function LocationDisplay() {
  const { pathname } = useLocation();
  return <span data-testid="location">{pathname}</span>;
}

vi.mock('../context/AuthContext', () => ({
  useAuth: () => ({
    loginDemo: mockLoginDemo,
    isAuthenticated: false,
    loading: false,
  }),
}));

describe('LoginPage', () => {
  const renderLoginPage = () => render(
    <MemoryRouter initialEntries={['/login']}>
      <ToastProvider>
        <Routes>
          <Route path="/login" element={<LoginPage />} />
          <Route path="/dashboard" element={<div>Dashboard</div>} />
        </Routes>
        <LocationDisplay />
      </ToastProvider>
    </MemoryRouter>
  );

  it('submits email and password', async () => {
    mockLoginDemo.mockClear();
    renderLoginPage();

    fireEvent.change(screen.getByLabelText(/Email Address/i), { target: { value: 'test@example.com' } });
    fireEvent.change(screen.getByLabelText(/Password/i), { target: { value: 'secret1234' } });
    fireEvent.click(screen.getByRole('button', { name: /Sign in/i }));

    await waitFor(() => {
      expect(mockLoginDemo).toHaveBeenCalledWith('test@example.com');
      expect(screen.getByTestId('location')).toHaveTextContent('/dashboard');
    });
    expect(screen.getByText(/Demo Mode/i)).toBeInTheDocument();
  });

  it('enters Demo Mode without credentials and redirects to the dashboard', async () => {
    mockLoginDemo.mockClear();
    renderLoginPage();

    fireEvent.click(screen.getByRole('button', { name: /Log in without credentials/i }));

    await waitFor(() => {
      expect(mockLoginDemo).toHaveBeenCalledWith(undefined);
      expect(screen.getByTestId('location')).toHaveTextContent('/dashboard');
    });
  });
});
