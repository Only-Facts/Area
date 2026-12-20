CREATE TABLE workflows (
  id UUID PRIMARY KEY,
  owner_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  name VARCHAR(100) NOT NULL,
  enabled BOOLEAN NOT NULL,
  action TEXT NOT NULL,
  reactions TEXT NOT NULL,
  trigger_state TEXT,
  last_error VARCHAR(500),
  last_triggered_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ NOT NULL,
  updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX workflows_owner_idx ON workflows (owner_id, created_at, id);
CREATE INDEX workflows_enabled_idx ON workflows (enabled) WHERE enabled;
