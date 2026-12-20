import api from './api';

export const reviewService = {
  async startReview(prId, payload = {}) {
    const { data } = await api.post(`/reviews/pull-requests/${prId}/start`, payload);
    return data.data;
  },
  async listReviews() {
    const { data } = await api.get('/reviews');
    return data.data;
  },
  async getReview(reviewId) {
    const { data } = await api.get(`/reviews/${reviewId}`);
    return data.data;
  },
  async publishReview(reviewId, payload) {
    const { data } = await api.post(`/reviews/${reviewId}/publish`, payload);
    return data.data;
  },
  async exportMarkdown(reviewId) {
    const response = await api.get(`/reviews/${reviewId}/export`, { responseType: 'text' });
    return response.data;
  },
  async getHistory() {
    const { data } = await api.get('/history');
    return data.data;
  },
};
