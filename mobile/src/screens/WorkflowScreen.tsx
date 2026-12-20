import { useCallback, useState } from 'react'
import { Text, View } from 'react-native'
import { fetchExecutions, fetchWorkflow, setWorkflowEnabled } from '../api/workflows'
import Badge from '../components/Badge'
import Button from '../components/Button'
import Card from '../components/Card'
import Message from '../components/Message'
import Screen from '../components/Screen'
import Toggle from '../components/Toggle'
import { useResource } from '../hooks/useResource'
import type { ExecutionStatus, ReactionStatus, Step, Workflow } from '../types/api'
import { conditionLabel, stepLabel, triggerLabel } from '../workflowSummary'

const tones: Record<ExecutionStatus | ReactionStatus, 'success' | 'danger' | 'warning' | 'neutral'> = {
  SUCCEEDED: 'success',
  FAILED: 'danger',
  UNKNOWN: 'warning',
  CANCELLED: 'neutral',
  PENDING: 'neutral',
  RUNNING: 'neutral',
  STARTED: 'neutral',
}

function Heading({ children }: { children: string }) {
  return (
    <Text accessibilityRole="header" className="pt-2 text-xs font-medium uppercase tracking-wider text-subtle">
      {children}
    </Text>
  )
}

function StepList({ steps }: { steps: Step[] }) {
  return (
    <View className="gap-1.5">
      {steps.map((step) => (
        <Text key={step.id ?? step.operation} className="text-sm text-fg">
          {stepLabel(step)}
        </Text>
      ))}
    </View>
  )
}

function Structure({ workflow }: { workflow: Workflow }) {
  const condition = workflow.condition
  return (
    <Card>
      <Text className="text-xs font-medium uppercase tracking-wider text-accent">When</Text>
      <StepList steps={[workflow.action]} />
      {workflow.reactions.length > 0 && (
        <>
          <Text className="text-xs font-medium uppercase tracking-wider text-muted">Then</Text>
          <StepList steps={workflow.reactions} />
        </>
      )}
      {condition && (
        <View className="gap-3 rounded-xl border border-warning/40 p-3">
          <Text className="text-sm font-medium text-warning">If {conditionLabel(condition)}</Text>
          <Text className="text-xs font-medium uppercase tracking-wider text-muted">True</Text>
          <StepList steps={condition.whenTrue} />
          <Text className="text-xs font-medium uppercase tracking-wider text-muted">False</Text>
          <StepList steps={condition.whenFalse} />
        </View>
      )}
    </Card>
  )
}

function History({ id }: { id: string }) {
  const load = useCallback(() => fetchExecutions(id), [id])
  const executions = useResource(load)
  return (
    <View className="gap-2">
      <Heading>Activity</Heading>
      <Message error={executions.error} text={executions.loading ? 'Loading…' : undefined} />
      {executions.data?.length === 0 && <Text className="text-sm text-muted">No runs yet.</Text>}
      {executions.data?.map((execution) => (
        <View key={execution.id} className="gap-2 rounded-xl border border-line bg-surface px-4 py-3">
          <View className="flex-row flex-wrap items-center gap-2">
            <Badge tone={tones[execution.status]} label={execution.status.toLowerCase()} />
            {execution.branch && <Badge tone="warning" label={`${execution.branch.toLowerCase()} branch`} />}
            <Text className="ml-auto text-xs text-subtle" style={{ fontVariant: ['tabular-nums'] }}>
              {new Date(execution.createdAt).toLocaleString()}
            </Text>
          </View>
          <Text className="text-sm text-fg">{triggerLabel(execution)}</Text>
          {execution.message && <Text className="text-sm text-muted">{execution.message}</Text>}
          {execution.reactions.map((reaction) => (
            <View key={reaction.stepId} className="flex-row flex-wrap items-center gap-2">
              <Badge tone={tones[reaction.status]} label={reaction.status.toLowerCase()} />
              <Text className="text-xs text-muted">
                {reaction.service} · {reaction.operation.replaceAll('_', ' ')}
              </Text>
            </View>
          ))}
        </View>
      ))}
      <Button label="Refresh activity" variant="secondary" onPress={() => void executions.reload()} />
    </View>
  )
}

export default function WorkflowScreen({ id, onBack }: { id: string; onBack: () => void }) {
  const load = useCallback(() => fetchWorkflow(id), [id])
  const workflow = useResource(load)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState<unknown>()

  async function toggle(enabled: boolean) {
    setBusy(true)
    setError(undefined)
    try {
      await setWorkflowEnabled(id, enabled)
      await workflow.reload()
    } catch (failure) {
      setError(failure)
    } finally {
      setBusy(false)
    }
  }

  return (
    <Screen title={workflow.data?.name ?? 'Workflow'} onBack={onBack}>
      <Message error={workflow.error ?? error} text={workflow.loading ? 'Loading…' : undefined} />
      {workflow.data && (
        <>
          <View className="flex-row items-center justify-between rounded-xl border border-line bg-surface px-4 py-3">
            <Text className="text-base text-fg">{workflow.data.enabled ? 'Enabled' : 'Disabled'}</Text>
            <Toggle
              label="Enabled"
              value={workflow.data.enabled}
              disabled={busy}
              onChange={(value) => void toggle(value)}
            />
          </View>
          {workflow.data.lastError && <Badge tone="danger" label={workflow.data.lastError} />}
          <Structure workflow={workflow.data} />
        </>
      )}
      <History id={id} />
    </Screen>
  )
}
