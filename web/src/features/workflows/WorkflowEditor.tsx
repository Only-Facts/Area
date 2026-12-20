import { useMutation, useQueryClient } from '@tanstack/react-query'
import { useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { saveWorkflow } from '../../api/workflows'
import ErrorAlert from '../../components/ErrorAlert'
import { Alert, Button, Panel, Switch, TextField } from '../../components/ui'
import { useI18n } from '../../i18n/context'
import type { Connection, Service, Step, Workflow } from '../../types/api'
import ConditionEditor from './ConditionEditor'
import {
  availableVariables,
  findOperation,
  firstProblem,
  nextStepId,
  sectionSteps,
  withSection,
  type Draft,
  type Problem,
  type Section,
  type Selection,
} from './definition'
import OperationPalette from './OperationPalette'
import StepEditor from './StepEditor'
import WorkflowCanvas from './WorkflowCanvas'

interface Props {
  services: Service[]
  connections: Connection[]
  workflow?: Workflow
}

export default function WorkflowEditor({ services, connections, workflow }: Props) {
  const { t } = useI18n()
  const navigate = useNavigate()
  const queryClient = useQueryClient()
  const [name, setName] = useState(workflow?.name ?? '')
  const [enabled, setEnabled] = useState(workflow?.enabled ?? true)
  const [draft, setDraft] = useState<Draft>({
    action: workflow?.action ?? null,
    reactions: workflow?.reactions ?? [],
    condition: workflow?.condition ?? null,
  })
  const [selected, setSelected] = useState<Selection>(null)
  const [target, setTarget] = useState<Section>('reactions')
  const [problem, setProblem] = useState<Problem | null>(null)

  const save = useMutation({
    mutationFn: (action: Step) => saveWorkflow({ name, enabled, ...draft, action }, workflow?.id),
    onSuccess: async (saved) => {
      await queryClient.invalidateQueries({ queryKey: ['workflows'] })
      queryClient.setQueryData(['workflow', saved.id], saved)
      if (!workflow) void navigate(`/workflows/${saved.id}`, { replace: true })
    },
  })

  function select(selection: Selection) {
    setSelected(selection)
    if (selection?.kind === 'reaction') setTarget(selection.section)
  }

  function pickTrigger(service: string, operation: string) {
    setDraft({ ...draft, action: { service, operation, params: {} } })
    select({ kind: 'trigger' })
  }

  function pickReaction(service: string, operation: string) {
    const section = draft.condition ? target : 'reactions'
    const steps = sectionSteps(draft, section)
    const step = { id: nextStepId(draft, service), service, operation, params: {} }
    setDraft(withSection(draft, section, [...steps, step]))
    select({ kind: 'reaction', section, index: steps.length })
  }

  function addCondition() {
    setDraft({ ...draft, condition: { left: '', operator: 'CONTAINS', right: '', whenTrue: [], whenFalse: [] } })
    select({ kind: 'condition' })
    setTarget('whenTrue')
  }

  function updateReaction(section: Section, index: number, step: Step) {
    setDraft(
      withSection(
        draft,
        section,
        sectionSteps(draft, section).map((current, i) => (i === index ? step : current)),
      ),
    )
  }

  function removeReaction(section: Section, index: number) {
    setDraft(
      withSection(
        draft,
        section,
        sectionSteps(draft, section).filter((_, i) => i !== index),
      ),
    )
    setSelected(null)
  }

  function onSubmit(event: FormEvent) {
    event.preventDefault()
    const found = firstProblem(services, draft)
    setProblem(found)
    if (found) {
      if (found.selection) select(found.selection)
      return
    }
    if (draft.action) save.mutate(draft.action)
  }

  const reaction = selected?.kind === 'reaction' ? sectionSteps(draft, selected.section)[selected.index] : undefined

  return (
    <form className="flex flex-col gap-6" onSubmit={onSubmit} noValidate>
      <div className="flex flex-col gap-4 md:flex-row md:items-end">
        <div className="md:w-96">
          <TextField
            label={t('editor.name')}
            name="name"
            required
            maxLength={100}
            value={name}
            onChange={(event) => setName(event.target.value)}
          />
        </div>
        <div className="md:pb-2.5">
          <Switch label={t('editor.enabled')} checked={enabled} onChange={setEnabled} />
        </div>
        <Button type="submit" className="md:ml-auto" loading={save.isPending} disabled={!name.trim()}>
          {t('editor.save')}
        </Button>
      </div>
      {problem && <Alert>{t(problem.message, { field: problem.field ?? '' })}</Alert>}
      <ErrorAlert error={save.error} />
      <p role="status" className="text-sm text-accent empty:hidden">
        {save.isSuccess ? t('editor.saved') : ''}
      </p>
      <div className="grid gap-6 lg:grid-cols-[16rem_1fr_20rem]">
        <OperationPalette
          services={services}
          connections={connections}
          target={target}
          hasCondition={draft.condition !== null}
          onTargetChange={setTarget}
          onPickTrigger={pickTrigger}
          onPickReaction={pickReaction}
          onAddCondition={addCondition}
        />
        <WorkflowCanvas services={services} draft={draft} selected={selected} onSelect={select} />
        <Panel className="p-4">
          {selected?.kind === 'trigger' && draft.action && (
            <StepEditor
              key="trigger"
              step={draft.action}
              operation={findOperation(services, draft.action, 'actions')}
              variables={null}
              onChange={(action) => setDraft({ ...draft, action })}
            />
          )}
          {selected?.kind === 'condition' && draft.condition && (
            <ConditionEditor
              condition={draft.condition}
              variables={availableVariables(services, draft, { kind: 'condition' })}
              onChange={(condition) => setDraft({ ...draft, condition })}
              onRemove={() => {
                setDraft({ ...draft, condition: null })
                setSelected(null)
                setTarget('reactions')
              }}
            />
          )}
          {selected?.kind === 'reaction' && reaction && (
            <StepEditor
              key={reaction.id}
              step={reaction}
              operation={findOperation(services, reaction, 'reactions')}
              variables={availableVariables(services, draft, selected)}
              onChange={(step) => updateReaction(selected.section, selected.index, step)}
              onRemove={() => removeReaction(selected.section, selected.index)}
            />
          )}
          {(selected === null || (selected.kind === 'trigger' && !draft.action)) && (
            <p className="text-sm text-muted">{draft.action ? t('editor.selectStep') : t('editor.incomplete')}</p>
          )}
        </Panel>
      </div>
    </form>
  )
}
