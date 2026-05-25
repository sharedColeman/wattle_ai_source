import { useCallback, useEffect, useRef, useState } from 'react';
import { Alert, Badge, Button, Col, Form, Pagination, Row, Spinner, Table } from 'react-bootstrap';
import { FiEdit2, FiEye, FiEyeOff, FiFolder, FiTag, FiTrash2 } from 'react-icons/fi';
import { deleteSource, getClassifications, getTags, searchSources, updateSource } from './api/apiService';
import ClassificationModal from './ClassificationModal';
import ConfirmModal from './ConfirmModal';
import SourceEditModal from './SourceEditModal';
import TagModal from './TagModal';

const PAGE_SIZE = 20;

export default function SourcesTab() {
  const [sources, setSources] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [classificationFilter, setClassificationFilter] = useState('');
  const [isReadFilter, setIsReadFilter] = useState('');
  const [classifications, setClassifications] = useState([]);
  const [allTags, setAllTags] = useState([]);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);
  const [selectedSource, setSelectedSource] = useState(null);
  const [showEditModal, setShowEditModal] = useState(false);
  const [showTagModal, setShowTagModal] = useState(false);
  const [showClassModal, setShowClassModal] = useState(false);
  const [showConfirmDelete, setShowConfirmDelete] = useState(false);
  const [sourceToDelete, setSourceToDelete] = useState(null);
  const [expandedId, setExpandedId] = useState(null);
  const debounceRef = useRef(null);

  const loadSources = useCallback(async (query, classId, isRead, pg) => {
    setLoading(true);
    setError(null);
    try {
      const params = { page: pg, size: PAGE_SIZE, sortBy: 'dateAdded', sortDir: 'desc' };
      if (query) params.query = query;
      if (classId) params.classificationId = classId;
      if (isRead !== '') params.isRead = isRead;
      const data = await searchSources(params);
      setSources(data.content);
      setTotalPages(data.totalPages);
      setTotalElements(data.totalElements);
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    getClassifications().then(setClassifications).catch(() => {});
    getTags().then(setAllTags).catch(() => {});
    loadSources('', '', '', 0);
  }, [loadSources]);

  const handleSearchChange = e => {
    const val = e.target.value;
    setSearchQuery(val);
    setPage(0);
    clearTimeout(debounceRef.current);
    debounceRef.current = setTimeout(() => loadSources(val, classificationFilter, isReadFilter, 0), 300);
  };

  const handleFilterChange = (classId, isRead, pg) => {
    loadSources(searchQuery, classId, isRead, pg);
  };

  const handleToggleRead = async source => {
    try {
      const updated = await updateSource(source.id, { isRead: !source.isRead });
      setSources(prev => prev.map(s => s.id === source.id ? updated : s));
    } catch (e) {
      setError(e.message);
    }
  };

  const handleEditSave = async ({ notes }) => {
    try {
      const updated = await updateSource(selectedSource.id, { notes });
      setSources(prev => prev.map(s => s.id === selectedSource.id ? updated : s));
      setShowEditModal(false);
    } catch (e) {
      setError(e.message);
    }
  };

  const handleTagSave = async ({ tagIds, newTagName }) => {
    try {
      const updated = await updateSource(selectedSource.id, { tagIds });
      setSources(prev => prev.map(s => s.id === selectedSource.id ? updated : s));
      setShowTagModal(false);
    } catch (e) {
      setError(e.message);
    }
  };

  const handleClassSave = async ({ classificationId }) => {
    try {
      const updated = await updateSource(selectedSource.id, { classificationId });
      setSources(prev => prev.map(s => s.id === selectedSource.id ? updated : s));
      setShowClassModal(false);
    } catch (e) {
      setError(e.message);
    }
  };

  const handleConfirmDelete = async () => {
    try {
      await deleteSource(sourceToDelete.id);
      setSources(prev => prev.filter(s => s.id !== sourceToDelete.id));
      setShowConfirmDelete(false);
    } catch (e) {
      setError(e.message);
    }
  };

  const clearFilters = () => {
    setSearchQuery('');
    setClassificationFilter('');
    setIsReadFilter('');
    setPage(0);
    loadSources('', '', '', 0);
  };

  return (
    <div>
      <h4 className="mb-3">Sources</h4>
      {error && <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>}

      <Row className="mb-3 g-2 align-items-end">
        <Col md={4}>
          <Form.Control
            placeholder="Search titles and summaries…"
            value={searchQuery}
            onChange={handleSearchChange}
          />
        </Col>
        <Col md={3}>
          <Form.Select value={classificationFilter} onChange={e => {
            setClassificationFilter(e.target.value);
            setPage(0);
            handleFilterChange(e.target.value, isReadFilter, 0);
          }}>
            <option value="">All Classifications</option>
            {classifications.map(c => <option key={c.id} value={c.id}>{c.name}</option>)}
          </Form.Select>
        </Col>
        <Col md={2}>
          <Form.Select value={isReadFilter} onChange={e => {
            setIsReadFilter(e.target.value);
            setPage(0);
            handleFilterChange(classificationFilter, e.target.value, 0);
          }}>
            <option value="">All</option>
            <option value="true">Read</option>
            <option value="false">Unread</option>
          </Form.Select>
        </Col>
        <Col md="auto">
          <Button variant="outline-secondary" onClick={clearFilters}>Clear Filters</Button>
        </Col>
      </Row>

      <small className="text-muted d-block mb-2">{totalElements} sources found</small>

      {loading ? (
        <div className="text-center py-4"><Spinner animation="border" /></div>
      ) : (
        <Table striped hover responsive size="sm">
          <thead>
            <tr>
              <th>Title</th>
              <th>Summary</th>
              <th>Classification</th>
              <th>Tags</th>
              <th>Date Added</th>
              <th>Read</th>
              <th>Actions</th>
            </tr>
          </thead>
          <tbody>
            {sources.length === 0 ? (
              <tr><td colSpan={7} className="text-center text-muted">No sources found</td></tr>
            ) : sources.map(source => (
              <>
                <tr key={source.id} style={{ cursor: 'pointer' }}>
                  <td onClick={() => setExpandedId(expandedId === source.id ? null : source.id)}>
                    {source.title || source.url}
                  </td>
                  <td>{source.briefSummary}</td>
                  <td>{source.classificationName}</td>
                  <td>
                    {(source.tags ?? []).map(t => (
                      <Badge key={t} bg="secondary" pill className="me-1">{t}</Badge>
                    ))}
                  </td>
                  <td>{source.dateAdded ? new Date(source.dateAdded).toLocaleDateString() : ''}</td>
                  <td>{source.isRead ? '✓' : ''}</td>
                  <td>
                    <div className="d-flex gap-1">
                      <Button size="sm" variant="outline-info"
                        aria-label={source.isRead ? 'Mark unread' : 'Mark read'}
                        onClick={() => handleToggleRead(source)}>
                        {source.isRead ? <FiEyeOff /> : <FiEye />}
                      </Button>
                      <Button size="sm" variant="outline-secondary"
                        aria-label="Edit notes"
                        onClick={() => { setSelectedSource(source); setShowEditModal(true); }}>
                        <FiEdit2 />
                      </Button>
                      <Button size="sm" variant="outline-warning"
                        aria-label="Edit tags"
                        onClick={() => { setSelectedSource(source); setShowTagModal(true); }}>
                        <FiTag />
                      </Button>
                      <Button size="sm" variant="outline-primary"
                        aria-label="Set classification"
                        onClick={() => { setSelectedSource(source); setShowClassModal(true); }}>
                        <FiFolder />
                      </Button>
                      <Button size="sm" variant="outline-danger"
                        aria-label="Delete source"
                        onClick={() => { setSourceToDelete(source); setShowConfirmDelete(true); }}>
                        <FiTrash2 />
                      </Button>
                    </div>
                  </td>
                </tr>
                {expandedId === source.id && (
                  <tr key={`${source.id}-detail`}>
                    <td colSpan={7} className="ps-4">
                      <strong>Detailed Summary:</strong> {source.detailedSummary}
                      {source.notes && <><br /><strong>Notes:</strong> {source.notes}</>}
                    </td>
                  </tr>
                )}
              </>
            ))}
          </tbody>
        </Table>
      )}

      {totalPages > 1 && (
        <Pagination className="mt-3">
          <Pagination.Prev disabled={page === 0} onClick={() => { setPage(p => p - 1); loadSources(searchQuery, classificationFilter, isReadFilter, page - 1); }} />
          {[...Array(totalPages)].map((_, i) => (
            <Pagination.Item key={i} active={i === page} onClick={() => { setPage(i); loadSources(searchQuery, classificationFilter, isReadFilter, i); }}>
              {i + 1}
            </Pagination.Item>
          ))}
          <Pagination.Next disabled={page === totalPages - 1} onClick={() => { setPage(p => p + 1); loadSources(searchQuery, classificationFilter, isReadFilter, page + 1); }} />
        </Pagination>
      )}

      {selectedSource && (
        <>
          <SourceEditModal
            show={showEditModal}
            source={selectedSource}
            onSave={handleEditSave}
            onClose={() => setShowEditModal(false)}
          />
          <TagModal
            show={showTagModal}
            source={selectedSource}
            allTags={allTags}
            onSave={handleTagSave}
            onClose={() => setShowTagModal(false)}
          />
          <ClassificationModal
            show={showClassModal}
            source={selectedSource}
            classifications={classifications}
            onSave={handleClassSave}
            onClose={() => setShowClassModal(false)}
          />
        </>
      )}

      <ConfirmModal
        show={showConfirmDelete}
        message="Are you sure you want to delete this source?"
        onConfirm={handleConfirmDelete}
        onCancel={() => setShowConfirmDelete(false)}
      />
    </div>
  );
}
