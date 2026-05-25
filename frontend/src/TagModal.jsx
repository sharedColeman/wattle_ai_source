import { useState } from 'react';
import { Badge, Button, Form, Modal } from 'react-bootstrap';

export default function TagModal({ show, source, allTags, onSave, onClose }) {
  const sourceTags = new Set(source?.tags ?? []);
  const [selected, setSelected] = useState(
    allTags.filter(t => sourceTags.has(t.name)).map(t => t.id)
  );
  const [newTagName, setNewTagName] = useState('');

  const toggle = id =>
    setSelected(prev =>
      prev.includes(id) ? prev.filter(x => x !== id) : [...prev, id]
    );

  const handleSave = () => onSave({ tagIds: selected, newTagName: newTagName.trim() || null });

  return (
    <Modal show={show} onHide={onClose} centered>
      <Modal.Header closeButton>
        <Modal.Title>Edit Tags</Modal.Title>
      </Modal.Header>
      <Modal.Body>
        <div className="mb-3">
          {allTags.map(tag => (
            <Form.Check
              key={tag.id}
              type="checkbox"
              label={tag.name}
              checked={selected.includes(tag.id)}
              onChange={() => toggle(tag.id)}
            />
          ))}
        </div>
        <Form.Control
          placeholder="Create new tag…"
          value={newTagName}
          onChange={e => setNewTagName(e.target.value)}
          aria-label="New tag name"
        />
      </Modal.Body>
      <Modal.Footer>
        <Button variant="secondary" onClick={onClose}>Cancel</Button>
        <Button variant="primary" onClick={handleSave}>Save</Button>
      </Modal.Footer>
    </Modal>
  );
}
