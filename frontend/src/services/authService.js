import api from './api';

export const authService = {
  async register(payload) {
    const { data } = await api.post('/auth/register', payload);
    return data.data;
  },
  async login(payload) {
    const { data } = await api.post('/auth/login', payload);
    return data.data;
  },
  async logout() {
    try {
      await api.post('/auth/logout');
    } finally {
      localStorage.removeItem('auth_token');
      localStorage.removeItem('auth_user');
    }
  },
  async me() {
    const { data } = await api.get('/auth/me');
    return data.data;
  },
  async updateProfile(payload) {
    const { data } = await api.put('/users/profile', payload);
    return data.data;
  },
  async changePassword(payload) {
    const { data } = await api.put('/users/password', payload);
    return data;
  },
};
