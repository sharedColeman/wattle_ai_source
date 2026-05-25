import { http, HttpResponse } from 'msw';
import { server } from '../mocks/server';
import { startIngestion, searchSources } from './apiService';

describe('apiService', () => {
  it('shouldCallCorrectEndpoint_whenStartIngestionCalled', async () => {
    const result = await startIngestion(['https://example.com']);
    expect(result.jobId).toBe(1);
    expect(result.status).toBe('PENDING');
  });

  it('shouldExtractErrorMessage_whenServerReturns400', async () => {
    server.use(
      http.post('/api/source-retrieval/ingestion/start', () =>
        HttpResponse.json({ message: 'URL list must not be empty' }, { status: 400 })
      )
    );
    await expect(startIngestion([])).rejects.toThrow('URL list must not be empty');
  });

  it('shouldReturnPagedSources_whenSearchCalled', async () => {
    server.use(
      http.get('/api/source-retrieval/sources', () =>
        HttpResponse.json({
          content: [{ id: 1, title: 'Test Article' }],
          page: 0, size: 20, totalElements: 1, totalPages: 1
        })
      )
    );
    const result = await searchSources({ query: 'test' });
    expect(result.totalElements).toBe(1);
    expect(result.content[0].title).toBe('Test Article');
  });
});
