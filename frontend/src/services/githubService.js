import api from './api';

export const githubService = {
  async connectAccount(payload) {
    const { data } = await api.post('/github/connect', payload);
    return data.data;
  },
  async getAccount() {
    const { data } = await api.get('/github/account');
    return data.data;
  },
  async disconnectAccount() {
    const { data } = await api.delete('/github/account');
    return data;
  },
  async syncRepositories() {
    const { data } = await api.post('/github/repositories/sync');
    return data.data;
  },
  async listRepositories() {
    const { data } = await api.get('/github/repositories');
    return data.data;
  },
  async getRepository(repoId) {
    const { data } = await api.get(`/github/repositories/${repoId}`);
    return data.data;
  },
  async getBranches(repoId) {
    const { data } = await api.get(`/github/repositories/${repoId}/branches`);
    return data.data;
  },
  async syncPullRequests(repoId, state = 'open') {
    const { data } = await api.post(`/github/repositories/${repoId}/pulls/sync`, null, { params: { state } });
    return data.data;
  },
  async listRepoPullRequests(repoId) {
    const { data } = await api.get(`/github/repositories/${repoId}/pulls`);
    return data.data;
  },
  async listAllPullRequests() {
    const { data } = await api.get('/github/pulls');
    return data.data;
  },
  async getPullRequest(prId) {
    const { data } = await api.get(`/github/pulls/${prId}`);
    return data.data;
  },
  async getPullRequestFiles(prId) {
    const { data } = await api.get(`/github/pulls/${prId}/files`);
    return data.data;
  },
};
