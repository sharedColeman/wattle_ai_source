import { http, HttpResponse } from 'msw';

const BASE = '/api/source-retrieval';

export const handlers = [
  http.post(`${BASE}/ingestion/start`, () =>
    HttpResponse.json(
      { jobId: 1, status: 'PENDING', totalUrls: 1, processed: 0, failedCount: 0, errorMessage: null, percentComplete: 0 },
      { status: 202 }
    )
  ),
  http.post(`${BASE}/ingestion/:jobId/cancel`, () =>
    HttpResponse.json({ jobId: 1, status: 'CANCELLED', totalUrls: 1, processed: 0, failedCount: 0, errorMessage: null, percentComplete: 0 })
  ),
  http.get(`${BASE}/ingestion/:jobId/status`, () =>
    HttpResponse.json({ jobId: 1, status: 'COMPLETED', totalUrls: 1, processed: 1, failedCount: 0, errorMessage: null, percentComplete: 100 })
  ),
  http.get(`${BASE}/sources`, () =>
    HttpResponse.json({ content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 })
  ),
  http.put(`${BASE}/sources/:id`, () =>
    HttpResponse.json({ id: 1, url: 'https://example.com', title: 'Test', briefSummary: '', detailedSummary: '', notes: '', isRead: false, classificationId: null, classificationName: null, tags: [], dateAdded: '2026-05-25T00:00:00Z', updatedAt: '2026-05-25T00:00:00Z' })
  ),
  http.delete(`${BASE}/sources/:id`, () => new HttpResponse(null, { status: 204 })),
  http.get(`${BASE}/tags`, () => HttpResponse.json([{ id: 1, name: 'java' }])),
  http.post(`${BASE}/tags`, () => HttpResponse.json({ id: 2, name: 'new-tag' }, { status: 201 })),
  http.get(`${BASE}/classifications`, () =>
    HttpResponse.json([{ id: 1, name: 'Tech', description: 'Technology topics' }])
  ),
  http.get(`${BASE}/classifications/overview`, () =>
    HttpResponse.json([{ id: 1, name: 'Tech', sourceCount: 2, sources: [] }])
  ),
];
