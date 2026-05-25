import { useState } from 'react';
import { Button, Form, Modal } from 'react-bootstrap';

export default function ClassificationModal({ show, source, classifications, onSave, onClose }) {
  const [selected, setSelected] = useState(source?.classificationId ?? '');

  const handleSave = () => onSave({ classificationId: selected || null });

  return (
    <Modal show={show} onHide={onClose} centered>
      <Modal.Header closeButton>
        <Modal.Title>Set Classification</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <Form.Select
          value={selected}
          onChange={e => setSelected(e.target.value ? Number(e.target.value) : '')}
          aria-label="Classification"
        >
          <option value="">— None —</option>
          {classifications.map(c => (
            <option key={c.id} value={c.id}>{c.name}</option>
          ))}
        </Form.Select>
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onClose}>Cancel</Button>
        <Button variant="primary" onClick={handleSave}>Save</Button>
      </Modal.Footer>
    </Modal>
  );
}
