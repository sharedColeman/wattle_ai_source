import { render, screen, fireEvent, waitFor, act } from '@testing-library/react';
import IngestionTab from './IngestionTab';

vi.mock('./api/apiService');
import * as api from './api/apiService';

const pendingJob = { jobId: 1, status: 'PENDING', totalUrls: 1, processed: 0, failedCount: 0, errorMessage: null, percentComplete: 0 };
const runningJob = { jobId: 1, status: 'RUNNING', totalUrls: 2, processed: 1, failedCount: 0, errorMessage: null, percentComplete: 50 };
const completedJob = { jobId: 1, status: 'COMPLETED', totalUrls: 2, processed: 2, failedCount: 0, errorMessage: null, percentComplete: 100 };

beforeEach(() => {
  vi.resetAllMocks();
  vi.mocked(api.getIngestionStatus).mockResolvedValue(completedJob);
});

afterEach(() => {
  vi.useRealTimers();
});

describe('IngestionTab', () => {
  it('shouldHideCancelButton_whenNotRunning', () => {
    render(<IngestionTab />);
    expect(screen.queryByRole('button', { name: /cancel/i })).not.toBeInTheDocument();
  });

  it('shouldShowProgressBar_whenIngestionStarts', async () => {
    vi.mocked(api.startIngestion).mockResolvedValue(pendingJob);
    render(<IngestionTab />);
    fireEvent.change(screen.getByRole('textbox'), { target: { value: 'https://example.com' } });
    fireEvent.click(screen.getByRole('button', { name: /start ingestion/i }));
    await waitFor(() => expect(screen.getByRole('progressbar')).toBeInTheDocument());
  });

  it('shouldShowCancelButton_whenIngestionRunning', async () => {
    vi.mocked(api.startIngestion).mockResolvedValue({ ...pendingJob, status: 'RUNNING' });
    render(<IngestionTab />);
    fireEvent.change(screen.getByRole('textbox'), { target: { value: 'https://example.com' } });
    fireEvent.click(screen.getByRole('button', { name: /start ingestion/i }));
    await waitFor(() => expect(screen.getByRole('button', { name: /cancel/i })).toBeInTheDocument());
  });

  it('shouldUpdateProgressBar_whenStatusPolled', async () => {
    vi.useFakeTimers();
    vi.mocked(api.startIngestion).mockResolvedValue(runningJob);
    vi.mocked(api.getIngestionStatus).mockResolvedValue({ ...runningJob, percentComplete: 50 });

    render(<IngestionTab />);
    fireEvent.change(screen.getByRole('textbox'), { target: { value: 'https://a.com\nhttps://b.com' } });
    fireEvent.click(screen.getByRole('button', { name: /start ingestion/i }));

    await act(async () => { await Promise.resolve(); });
    act(() => { vi.advanceTimersByTime(3000); });
    await act(async () => {});

    expect(screen.getByRole('progressbar')).toHaveAttribute('aria-valuenow', '50');
  });

  it('shouldShowSuccessAlert_whenCompleted', async () => {
    vi.useFakeTimers();
    vi.mocked(api.startIngestion).mockResolvedValue(pendingJob);
    vi.mocked(api.getIngestionStatus).mockResolvedValue(completedJob);

    render(<IngestionTab />);
    fireEvent.change(screen.getByRole('textbox'), { target: { value: 'https://example.com' } });
    fireEvent.click(screen.getByRole('button', { name: /start ingestion/i }));

    await act(async () => { await Promise.resolve(); });
    act(() => { vi.advanceTimersByTime(3000); });
    await act(async () => {});

    expect(screen.getByRole('alert')).toHaveTextContent(/completed/i);
  });

  it('shouldShowErrorAlert_whenIngestionFails', async () => {
    vi.mocked(api.startIngestion).mockRejectedValue(new Error('Server error'));
    render(<IngestionTab />);
    fireEvent.change(screen.getByRole('textbox'), { target: { value: 'https://example.com' } });
    fireEvent.click(screen.getByRole('button', { name: /start ingestion/i }));
    await waitFor(() => expect(screen.getByRole('alert')).toHaveTextContent('Server error'));
  });
});
