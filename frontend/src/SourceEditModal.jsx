import { useState } from 'react';
import { Button, Form, Modal } from 'react-bootstrap';

export default function SourceEditModal({ show, source, onSave, onClose }) {
  const [notes, setNotes] = useState(source?.notes ?? '');

  const handleSave = () => onSave({ notes });

  return (
    <Modal show={show} onHide={onClose} centered>
      <Modal.Header closeButton>
        <Modal.Title>Edit Notes</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <Form.Control
          as="textarea"
          rows={5}
          value={notes}
          onChange={e => setNotes(e.target.value)}
          placeholder="Add your notes here…"
          aria-label="Notes"
        />
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onClose}>Cancel</Button>
        <Button variant="primary" onClick={handleSave}>Save</Button>
      </Modal.Footer>
    </Modal>
  );
}
