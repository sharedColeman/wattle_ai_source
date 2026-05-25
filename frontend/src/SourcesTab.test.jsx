import { act, render, screen, fireEvent, waitFor } from '@testing-library/react';
import SourcesTab from './SourcesTab';

vi.mock('./api/apiService');
import * as api from './api/apiService';

const mockSource = {
  id: 1, url: 'https://example.com', title: 'Test Article', briefSummary: 'A summary',
  detailedSummary: 'Details', notes: 'My notes', isRead: false,
  classificationId: 1, classificationName: 'Tech', tags: ['java'],
  dateAdded: '2026-05-25T10:00:00Z', updatedAt: '2026-05-25T10:00:00Z'
};

const pagedOne = { content: [mockSource], page: 0, size: 20, totalElements: 1, totalPages: 1 };
const pagedEmpty = { content: [], page: 0, size: 20, totalElements: 0, totalPages: 0 };

beforeEach(() => {
  vi.resetAllMocks();
  vi.mocked(api.searchSources).mockResolvedValue(pagedOne);
  vi.mocked(api.getClassifications).mockResolvedValue([{ id: 1, name: 'Tech', description: '' }]);
  vi.mocked(api.getTags).mockResolvedValue([{ id: 1, name: 'java' }]);
  vi.mocked(api.updateSource).mockResolvedValue({ ...mockSource, isRead: true });
  vi.mocked(api.deleteSource).mockResolvedValue({});
});

afterEach(() => vi.useRealTimers());

describe('SourcesTab', () => {
  it('shouldLoadSources_onMount', async () => {
    render(<SourcesTab />);
    await waitFor(() => expect(screen.getByText('Test Article')).toBeInTheDocument());
  });

  it('shouldFilterSources_whenSearchQueryChanges', async () => {
    render(<SourcesTab />);
    await waitFor(() => expect(screen.getByText('Test Article')).toBeInTheDocument());

    vi.useFakeTimers();
    fireEvent.change(screen.getByPlaceholderText(/search/i), { target: { value: 'react' } });
    act(() => { vi.advanceTimersByTime(300); });
    await act(async () => {});

    expect(api.searchSources).toHaveBeenCalledWith(expect.objectContaining({ query: 'react' }));
  });

  it('shouldOpenEditModal_whenEditButtonClicked', async () => {
    render(<SourcesTab />);
    await waitFor(() => screen.getByText('Test Article'));
    fireEvent.click(screen.getByRole('button', { name: /edit notes/i }));
    await waitFor(() => expect(screen.getByRole('dialog')).toBeInTheDocument());
  });

  it('shouldDeleteSource_whenConfirmModalAccepted', async () => {
    render(<SourcesTab />);
    await waitFor(() => screen.getByText('Test Article'));
    fireEvent.click(screen.getByRole('button', { name: /delete source/i }));
    await waitFor(() => screen.getByRole('dialog'));
    fireEvent.click(screen.getByRole('button', { name: /^delete$/i }));
    await waitFor(() => expect(api.deleteSource).toHaveBeenCalledWith(1));
  });

  it('shouldNotDeleteSource_whenConfirmModalCancelled', async () => {
    render(<SourcesTab />);
    await waitFor(() => screen.getByText('Test Article'));
    fireEvent.click(screen.getByRole('button', { name: /delete source/i }));
    await waitFor(() => screen.getByRole('dialog'));
    fireEvent.click(screen.getByRole('button', { name: /cancel/i }));
    expect(api.deleteSource).not.toHaveBeenCalled();
  });

  it('shouldToggleReadStatus_whenReadButtonClicked', async () => {
    render(<SourcesTab />);
    await waitFor(() => screen.getByText('Test Article'));
    fireEvent.click(screen.getByRole('button', { name: /mark read/i }));
    await waitFor(() =>
      expect(api.updateSource).toHaveBeenCalledWith(1, { isRead: true })
    );
  });
});
