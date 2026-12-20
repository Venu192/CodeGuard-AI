import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { authService } from '../services/authService';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const saved = localStorage.getItem('auth_user');
      return saved ? JSON.parse(saved) : null;
    } catch {
      return null;
    }
  });
  const [token, setToken] = useState(() => localStorage.getItem('auth_token'));
  const [isDemoMode, setIsDemoMode] = useState(() => localStorage.getItem('auth_demo_mode') === 'true');
  const [loading, setLoading] = useState(!!localStorage.getItem('auth_token'));

  const refreshProfile = useCallback(async () => {
    if (localStorage.getItem('auth_demo_mode') === 'true') {
      setLoading(false);
      return;
    }
    if (!localStorage.getItem('auth_token')) {
      setLoading(false);
      return;
    }
    try {
      const profile = await authService.me();
      setUser(profile);
      localStorage.setItem('auth_user', JSON.stringify(profile));
    } catch {
      localStorage.removeItem('auth_token');
      localStorage.removeItem('auth_user');
      localStorage.removeItem('auth_demo_mode');
      setToken(null);
      setUser(null);
      setIsDemoMode(false);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    refreshProfile();
  }, [refreshProfile]);

  const login = async (credentials) => {
    const res = await authService.login(credentials);
    localStorage.setItem('auth_token', res.accessToken);
    localStorage.setItem('auth_user', JSON.stringify(res.user));
    localStorage.removeItem('auth_demo_mode');
    setToken(res.accessToken);
    setUser(res.user);
    setIsDemoMode(false);
    return res.user;
  };

  const loginDemo = (email) => {
    const demoUser = {
      id: 'demo-user',
      fullName: 'Demo User',
      email: email || 'demo@example.com',
    };
    localStorage.removeItem('auth_token');
    localStorage.setItem('auth_user', JSON.stringify(demoUser));
    localStorage.setItem('auth_demo_mode', 'true');
    setToken(null);
    setUser(demoUser);
    setIsDemoMode(true);
    return demoUser;
  };

  const register = async (payload) => {
    const res = await authService.register(payload);
    localStorage.setItem('auth_token', res.accessToken);
    localStorage.setItem('auth_user', JSON.stringify(res.user));
    localStorage.removeItem('auth_demo_mode');
    setToken(res.accessToken);
    setUser(res.user);
    setIsDemoMode(false);
    return res.user;
  };

  const logout = async () => {
    if (!isDemoMode) {
      await authService.logout();
    }
    localStorage.removeItem('auth_token');
    localStorage.removeItem('auth_user');
    localStorage.removeItem('auth_demo_mode');
    setToken(null);
    setUser(null);
    setIsDemoMode(false);
  };

  return (
    <AuthContext.Provider
      value={{
        user,
        token,
        loading,
        isDemoMode,
        isAuthenticated: Boolean(user && (token || isDemoMode)),
        login,
        loginDemo,
        register,
        logout,
        refreshProfile,
        setUser,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used inside AuthProvider');
  return ctx;
};
