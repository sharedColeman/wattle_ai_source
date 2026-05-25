import { useEffect, useState } from 'react';
import { Alert, Badge, Button, Card, Col, Modal, Row, Spinner, Table } from 'react-bootstrap';
import { getOverview } from './api/apiService';

export default function OverviewTab() {
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedSource, setSelectedSource] = useState(null);
  const [showDetailModal, setShowDetailModal] = useState(false);

  useEffect(() => {
    setLoading(true);
    getOverview()
      .then(setCategories)
      .catch(e => setError(e.message))
      .finally(() => setLoading(false));
  }, []);

  if (loading) return <div className="text-center py-4"><Spinner animation="border" /></div>;

  return (
    <div>
      <h4 className="mb-3">Overview</h4>
      {error && <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>}

      <Row className="g-3">
        {categories.map(cat => (
          <Col key={cat.id} md={12}>
            <Card>
              <Card.Header className="d-flex justify-content-between align-items-center">
                <span>{cat.name}</span>
                <Badge bg="primary">{cat.sourceCount}</Badge>
              </Card.Header>
              <Card.Body className="p-0">
                {cat.sources.length === 0 ? (
                  <p className="text-muted p-3 mb-0">No sources in this category yet</p>
                ) : (
                  <Table striped hover responsive size="sm" className="mb-0">
                    <thead>
                      <tr>
                        <th>Title</th>
                        <th>Brief Summary</th>
                        <th>Tags</th>
                      </tr>
                    </thead>
                    <tbody>
                      {cat.sources.map(source => (
                        <tr key={source.id}>
                          <td>
                            <Button
                              variant="link"
                              className="p-0 text-start"
                              onClick={() => { setSelectedSource(source); setShowDetailModal(true); }}
                            >
                              {source.title || source.url}
                            </Button>
                          </td>
                          <td>{source.briefSummary}</td>
                          <td>
                            {(source.tags ?? []).map(t => (
                              <Badge key={t} bg="info" pill className="me-1">{t}</Badge>
                            ))}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                )}
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {selectedSource && (
        <Modal show={showDetailModal} onHide={() => setShowDetailModal(false)} centered size="lg">
          <Modal.Header closeButton>
            <Modal.Title>{selectedSource.title || selectedSource.url}</Modal.Title>
          </Modal.Header>
          <Modal.Body>
            <p>{selectedSource.detailedSummary}</p>
            {selectedSource.notes && <><strong>Notes:</strong><p>{selectedSource.notes}</p></>}
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setShowDetailModal(false)}>Close</Button>
          </Modal.Footer>
        </Modal>
      )}
    </div>
  );
}
