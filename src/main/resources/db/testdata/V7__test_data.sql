INSERT INTO classifications (name, description) VALUES
  ('Technology', 'Tech articles and product news'),
  ('Science',    'Scientific research and discoveries'),
  ('Finance',    'Markets, economics, investing');

INSERT INTO tags (name) VALUES
  ('AI'), ('Java'), ('Database'), ('Security'), ('Cloud');

-- Minimal sample sources — no embeddings (null is valid)
INSERT INTO sources (url, title, brief_summary, is_read) VALUES
  ('https://example.com/article-1', 'Sample Article One', 'A short summary of article one.', false),
  ('https://example.com/article-2', 'Sample Article Two', 'A short summary of article two.', true);
