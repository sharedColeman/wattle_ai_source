import { Container } from 'react-bootstrap';
import IngestionTab from './IngestionTab';
import OverviewTab from './OverviewTab';
import SourcesTab from './SourcesTab';

export default function DashboardPage({ activeTab }) {
  return (
    <Container fluid className="py-4">
      {activeTab === 'ingestion' && <IngestionTab />}
      {activeTab === 'sources' && <SourcesTab />}
      {activeTab === 'overview' && <OverviewTab />}
    </Container>
  );
}
