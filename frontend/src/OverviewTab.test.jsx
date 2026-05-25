import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import OverviewTab from './OverviewTab';

vi.mock('./api/apiService');
import * as api from './api/apiService';

const mockSource = {
  id: 1, title: 'React Article', briefSummary: 'About React hooks',
  detailedSummary: 'Detailed content about React hooks and state management.',
  notes: null, tags: ['react', 'javascript'],
};

const mockOverview = [
  { id: 1, name: 'Tech', sourceCount: 2, sources: [mockSource] },
  { id: 2, name: 'Science', sourceCount: 0, sources: [] },
];

beforeEach(() => {
  vi.resetAllMocks();
  vi.mocked(api.getOverview).mockResolvedValue(mockOverview);
});

describe('OverviewTab', () => {
  it('shouldDisplayCategoryCards_withCorrectSourceCount', async () => {
    render(<OverviewTab />);
    await waitFor(() => expect(screen.getByText('Tech')).toBeInTheDocument());
    expect(screen.getByText('2')).toBeInTheDocument();
    expect(screen.getByText('Science')).toBeInTheDocument();
  });

  it('shouldOpenDetailModal_whenTitleClicked', async () => {
    render(<OverviewTab />);
    await waitFor(() => screen.getByText('React Article'));
    fireEvent.click(screen.getByText('React Article'));
    await waitFor(() => expect(screen.getByRole('dialog')).toBeInTheDocument());
    expect(screen.getByText('Detailed content about React hooks and state management.')).toBeInTheDocument();
  });

  it('shouldDisplayTagBadges_forEachSource', async () => {
    render(<OverviewTab />);
    await waitFor(() => screen.getByText('React Article'));
    expect(screen.getByText('react')).toBeInTheDocument();
    expect(screen.getByText('javascript')).toBeInTheDocument();
  });

  it('shouldShowEmptyState_whenCategoryHasNoSources', async () => {
    render(<OverviewTab />);
    await waitFor(() =>
      expect(screen.getByText('No sources in this category yet')).toBeInTheDocument()
    );
  });
});
