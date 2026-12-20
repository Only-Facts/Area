CREATE TABLE executions (
  id UUID PRIMARY KEY,
  workflow_id UUID NOT NULL REFERENCES workflows (id) ON DELETE CASCADE,
  owner_id UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
  status VARCHAR(16) NOT NULL,
  message VARCHAR(500) NOT NULL,
  occurred_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX executions_workflow_idx ON executions (workflow_id, occurred_at DESC);
