import { Container, Nav, Navbar } from 'react-bootstrap';

export default function NavBar({ activeTab, onTabChange }) {
  return (
    <Navbar expand="lg" className="mb-0">
      <Container fluid>
        <Navbar.Brand>AI Source Retrieval</Navbar.Brand>
        <Nav className="me-auto">
          <Nav.Link
            active={activeTab === 'ingestion'}
            onClick={() => onTabChange('ingestion')}
          >
            Source Ingestion
          </Nav.Link>
          <Nav.Link
            active={activeTab === 'sources'}
            onClick={() => onTabChange('sources')}
          >
            View / Search Sources
          </Nav.Link>
          <Nav.Link
            active={activeTab === 'overview'}
            onClick={() => onTabChange('overview')}
          >
            Overview
          </Nav.Link>
        </Nav>
      </Container>
    </Navbar>
  );
}
