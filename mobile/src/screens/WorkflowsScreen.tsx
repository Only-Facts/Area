import { useState } from 'react'
import { Pressable, Text, View } from 'react-native'
import { logout } from '../api/auth'
import { fetchWorkflows, setWorkflowEnabled } from '../api/workflows'
import Badge from '../components/Badge'
import Button from '../components/Button'
import Message from '../components/Message'
import Screen from '../components/Screen'
import Toggle from '../components/Toggle'
import { useResource } from '../hooks/useResource'
import type { Workflow } from '../types/api'
import type { Navigate } from '../types/navigation'
import { flowSummary } from '../workflowSummary'

export default function WorkflowsScreen({ navigate }: { navigate: Navigate }) {
  const workflows = useResource(fetchWorkflows)
  const [error, setError] = useState<unknown>()

  async function toggle(workflow: Workflow) {
    setError(undefined)
    try {
      await setWorkflowEnabled(workflow.id, !workflow.enabled)
      await workflows.reload()
    } catch (failure) {
      setError(failure)
    }
  }

  return (
    <Screen
      title="Workflows"
      actions={<Button label="Settings" variant="secondary" onPress={() => navigate({ name: 'settings' })} />}
    >
      <Message error={workflows.error ?? error} text={workflows.loading ? 'Loading…' : undefined} />
      {workflows.data?.length === 0 && (
        <View className="gap-1 rounded-2xl border border-dashed border-line-strong p-6">
          <Text className="text-base font-medium text-fg">No workflows yet</Text>
          <Text className="text-sm text-muted">Create workflows in the AREA web app, then manage them here.</Text>
        </View>
      )}
      {Boolean(workflows.data?.length) && (
        <View className="overflow-hidden rounded-2xl border border-line bg-surface">
          {workflows.data?.map((workflow, index) => (
            <View
              key={workflow.id}
              className={`flex-row items-center gap-3 px-4 py-3 ${index > 0 ? 'border-t border-line' : ''}`}
            >
              <Pressable
                accessibilityRole="button"
                className="flex-1 gap-1 py-1 active:opacity-60"
                onPress={() => navigate({ name: 'workflow', id: workflow.id })}
              >
                <Text numberOfLines={1} className="text-base font-medium text-fg">
                  {workflow.name}
                </Text>
                <Text numberOfLines={2} className="text-sm text-muted">
                  {flowSummary(workflow)}
                </Text>
                {workflow.lastError && <Badge tone="danger" label={workflow.lastError} />}
              </Pressable>
              <Toggle
                label={`Enable ${workflow.name}`}
                value={workflow.enabled}
                onChange={() => void toggle(workflow)}
              />
            </View>
          ))}
        </View>
      )}
      <Button label="Refresh" variant="secondary" onPress={() => void workflows.reload()} />
      <Button label="Sign out" variant="danger" onPress={() => void logout()} />
    </Screen>
  )
}
