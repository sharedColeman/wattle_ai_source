import { useEffect, useRef, useState } from 'react';
import { Alert, Button, Form, ProgressBar } from 'react-bootstrap';
import { cancelIngestion, getIngestionStatus, startIngestion } from './api/apiService';

const TERMINAL = new Set(['COMPLETED', 'FAILED', 'CANCELLED']);

export default function IngestionTab() {
  const [urlInput, setUrlInput] = useState('');
  const [jobStatus, setJobStatus] = useState(null);
  const [percentComplete, setPercentComplete] = useState(0);
  const [processed, setProcessed] = useState(0);
  const [totalUrls, setTotalUrls] = useState(0);
  const [failedCount, setFailedCount] = useState(0);
  const [error, setError] = useState(null);
  const jobIdRef = useRef(null);
  const intervalRef = useRef(null);

  const stopPolling = () => {
    if (intervalRef.current) {
      clearInterval(intervalRef.current);
      intervalRef.current = null;
    }
  };

  useEffect(() => () => stopPolling(), []);

  const applyStatus = status => {
    setJobStatus(status.status);
    setPercentComplete(status.percentComplete);
    setProcessed(status.processed);
    setTotalUrls(status.totalUrls);
    setFailedCount(status.failedCount);
    if (TERMINAL.has(status.status)) stopPolling();
  };

  const startPolling = id => {
    intervalRef.current = setInterval(async () => {
      try {
        applyStatus(await getIngestionStatus(id));
      } catch (e) {
        setError(e.message);
        stopPolling();
      }
    }, 3000);
  };

  const parseUrls = input =>
    input.split(/[\n,]/).map(u => u.trim()).filter(Boolean);

  const handleSubmit = async e => {
    e.preventDefault();
    const urls = parseUrls(urlInput);
    if (!urls.length) { setError('Please enter at least one URL.'); return; }
    setError(null);
    setJobStatus('PENDING');
    try {
      const job = await startIngestion(urls);
      jobIdRef.current = job.jobId;
      applyStatus(job);
      if (!TERMINAL.has(job.status)) startPolling(job.jobId);
    } catch (e) {
      setError(e.message);
      setJobStatus(null);
    }
  };

  const handleCancel = async () => {
    stopPolling();
    try {
      if (jobIdRef.current) applyStatus(await cancelIngestion(jobIdRef.current));
    } catch (e) {
      setError(e.message);
    }
  };

  const isActive = jobStatus === 'PENDING' || jobStatus === 'RUNNING';

  return (
    <div>
      <h4 className="mb-3">Ingest URLs</h4>

      {error && (
        <Alert variant="danger" dismissible onClose={() => setError(null)}>{error}</Alert>
      )}

      {jobStatus === 'COMPLETED' && (
        <Alert variant="success">
          Completed — Processed {processed} / {totalUrls} URLs ({failedCount} failed)
        </Alert>
      )}

      <Form onSubmit={handleSubmit}>
        <Form.Group className="mb-3">
          <Form.Label>URLs</Form.Label>
          <Form.Control
            as="textarea"
            rows={8}
            value={urlInput}
            onChange={e => setUrlInput(e.target.value)}
            placeholder="One URL per line, or comma-separated"
            disabled={isActive}
          />
          <Form.Text className="text-muted">One URL per line, or comma-separated</Form.Text>
        </Form.Group>

        <div className="d-flex gap-2">
          <Button type="submit" disabled={isActive}>Start Ingestion</Button>
          {isActive && (
            <Button variant="warning" onClick={handleCancel}>Cancel</Button>
          )}
        </div>
      </Form>

      {jobStatus && !TERMINAL.has(jobStatus) && (
        <div className="mt-3">
          <ProgressBar
            now={percentComplete}
            label={`${percentComplete}%`}
            animated={isActive}
          />
          <small className="text-muted">{processed} / {totalUrls} URLs processed</small>
        </div>
      )}
    </div>
  );
}
