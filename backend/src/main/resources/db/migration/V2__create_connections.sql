CREATE TABLE connections (
  id UUID PRIMARY KEY,
  owner_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  service VARCHAR(64) NOT NULL,
  encrypted_secret TEXT NOT NULL,
  created_at TIMESTAMPTZ NOT NULL,
  UNIQUE (owner_id, service)
);
