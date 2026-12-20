ALTER TABLE workflows ADD COLUMN branch_condition TEXT;
ALTER TABLE workflows ADD COLUMN poll_lease_until TIMESTAMPTZ;

UPDATE workflows
SET reactions = (
  SELECT COALESCE(jsonb_agg(reaction || jsonb_build_object('id', 'step' || position) ORDER BY position), '[]'::jsonb)::text
  FROM jsonb_array_elements(workflows.reactions::jsonb) WITH ORDINALITY AS steps (reaction, position)
);

ALTER TABLE executions RENAME COLUMN occurred_at TO started_at;
ALTER TABLE executions ADD COLUMN event_key VARCHAR(200);
UPDATE executions SET event_key = 'legacy:' || id;
ALTER TABLE executions ALTER COLUMN event_key SET NOT NULL;
ALTER TABLE executions ADD COLUMN trigger_data TEXT NOT NULL DEFAULT '{}';
ALTER TABLE executions ADD COLUMN branch VARCHAR(8);
ALTER TABLE executions ADD COLUMN finished_at TIMESTAMPTZ;
UPDATE executions SET finished_at = started_at;
ALTER TABLE executions ALTER COLUMN message DROP NOT NULL;
ALTER TABLE executions ALTER COLUMN started_at DROP NOT NULL;
ALTER TABLE executions ADD COLUMN created_at TIMESTAMPTZ;
UPDATE executions SET created_at = COALESCE(started_at, NOW());
ALTER TABLE executions ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE executions ADD CONSTRAINT executions_event_unique UNIQUE (workflow_id, event_key);
ALTER TABLE executions ADD CONSTRAINT executions_status_check
  CHECK (status IN ('PENDING', 'RUNNING', 'SUCCEEDED', 'FAILED', 'CANCELLED'));
ALTER TABLE executions ADD CONSTRAINT executions_branch_check CHECK (branch IN ('TRUE', 'FALSE'));

DROP INDEX executions_workflow_idx;
CREATE INDEX executions_workflow_idx ON executions (workflow_id, created_at DESC);
CREATE INDEX executions_open_idx ON executions (workflow_id, created_at) WHERE status IN ('PENDING', 'RUNNING');

CREATE TABLE reaction_results (
  id UUID PRIMARY KEY,
  execution_id UUID NOT NULL REFERENCES executions (id) ON DELETE CASCADE,
  position INTEGER NOT NULL CHECK (position >= 0),
  step_id VARCHAR(32) NOT NULL,
  service VARCHAR(64) NOT NULL,
  operation VARCHAR(64) NOT NULL,
  status VARCHAR(16) NOT NULL CHECK (status IN ('STARTED', 'SUCCEEDED', 'FAILED', 'UNKNOWN')),
  message VARCHAR(500),
  started_at TIMESTAMPTZ NOT NULL,
  finished_at TIMESTAMPTZ,
  UNIQUE (execution_id, step_id),
  UNIQUE (execution_id, position)
);
