import axios from 'axios';

const api = axios.create({ baseURL: '/api/source-retrieval' });

api.interceptors.response.use(
  res => res,
  err => {
    const message = err.response?.data?.message ?? err.message ?? 'Unknown error';
    return Promise.reject(new Error(message));
  }
);

export const startIngestion = urls =>
  api.post('/ingestion/start', { urls }).then(r => r.data);
export const cancelIngestion = jobId =>
  api.post(`/ingestion/${jobId}/cancel`).then(r => r.data);
export const getIngestionStatus = jobId =>
  api.get(`/ingestion/${jobId}/status`).then(r => r.data);

export const searchSources = params =>
  api.get('/sources', { params }).then(r => r.data);
export const getSource = id =>
  api.get(`/sources/${id}`).then(r => r.data);
export const updateSource = (id, data) =>
  api.put(`/sources/${id}`, data).then(r => r.data);
export const deleteSource = id =>
  api.delete(`/sources/${id}`);
export const getSimilarSources = id =>
  api.get(`/sources/${id}/similar`).then(r => r.data);

export const getTags = () =>
  api.get('/tags').then(r => r.data);
export const createTag = name =>
  api.post('/tags', { name }).then(r => r.data);
export const deleteTag = id =>
  api.delete(`/tags/${id}`);

export const getClassifications = () =>
  api.get('/classifications').then(r => r.data);
export const getOverview = () =>
  api.get('/classifications/overview').then(r => r.data);
export const createClassification = data =>
  api.post('/classifications', data).then(r => r.data);
export const deleteClassification = id =>
  api.delete(`/classifications/${id}`);
