import { render, screen, fireEvent } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import NavBar from './NavBar';

const renderNavBar = (onTabChange = vi.fn()) =>
  render(
    <MemoryRouter>
      <NavBar onTabChange={onTabChange} activeTab="ingestion" />
    </MemoryRouter>
  );

describe('NavBar', () => {
  it('shouldRenderAllNavigationLinks', () => {
    renderNavBar();
    expect(screen.getByText('Source Ingestion')).toBeInTheDocument();
    expect(screen.getByText('View / Search Sources')).toBeInTheDocument();
    expect(screen.getByText('Overview')).toBeInTheDocument();
  });

  it('shouldCallOnTabChange_whenNavLinkClicked', () => {
    const onTabChange = vi.fn();
    renderNavBar(onTabChange);
    fireEvent.click(screen.getByText('Overview'));
    expect(onTabChange).toHaveBeenCalledWith('overview');
  });
});
