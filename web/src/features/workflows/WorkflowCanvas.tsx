import {
  Background,
  BackgroundVariant,
  Controls,
  MarkerType,
  ReactFlow,
  useReactFlow,
  type Edge,
  type Node,
} from '@xyflow/react'
import '@xyflow/react/dist/style.css'
import { useEffect, useMemo } from 'react'
import { useI18n } from '../../i18n/context'
import type { Service } from '../../types/api'
import ConditionNode, { type ConditionNodeData } from './ConditionNode'
import { describeCondition, findOperation, layoutWorkflow, type Draft, type Selection } from './definition'
import StepNode, { type StepNodeData } from './StepNode'

interface Props {
  services: Service[]
  draft: Draft
  selected: Selection
  onSelect: (selection: Selection) => void
}

const nodeTypes = { step: StepNode, condition: ConditionNode }

function FitWorkflow({ size }: { size: number }) {
  const { fitView, viewportInitialized } = useReactFlow()

  useEffect(() => {
    if (viewportInitialized) void fitView({ maxZoom: 1 })
  }, [fitView, size, viewportInitialized])

  return null
}

export default function WorkflowCanvas({ services, draft, selected, onSelect }: Props) {
  const { t } = useI18n()
  const { nodes, edges, selections } = useMemo(() => {
    const layout = layoutWorkflow(draft)
    const selections = new Map(layout.nodes.map((node) => [node.id, node.selection]))
    const isSelected = (selection: Selection) => JSON.stringify(selection) === JSON.stringify(selected)
    const nodes: Node<StepNodeData | ConditionNodeData>[] = layout.nodes.map((node) => {
      const position = { x: node.x, y: node.y }
      if (node.kind === 'condition') {
        const condition = draft.condition
        const summary = condition?.left
          ? describeCondition(condition, t(`condition.${condition.operator}`))
          : t('condition.title')
        return {
          id: node.id,
          type: 'condition',
          position,
          data: { label: t('editor.if'), summary, selected: isSelected(node.selection) },
        }
      }
      const kind = node.kind === 'trigger' ? 'actions' : 'reactions'
      const service = node.step && services.find((candidate) => candidate.name === node.step?.service)
      const operation = node.step && findOperation(services, node.step, kind)
      return {
        id: node.id,
        type: 'step',
        position,
        data: {
          kind: node.kind,
          label: node.kind === 'trigger' ? t('editor.when') : t('editor.then'),
          title: node.step ? (service?.displayName ?? node.step.service) : t('editor.chooseTrigger'),
          subtitle: node.step ? (operation?.description ?? node.step.operation) : t('editor.chooseTriggerLead'),
          stepId: node.step?.id ?? null,
          selected: isSelected(node.selection),
        },
      }
    })
    const edges: Edge[] = layout.edges.map((edge) => ({
      id: edge.id,
      source: edge.source,
      target: edge.target,
      sourceHandle: edge.branch ?? null,
      type: 'smoothstep',
      markerEnd: { type: MarkerType.ArrowClosed },
      label: edge.branch ? t(edge.branch === 'true' ? 'editor.true' : 'editor.false') : undefined,
    }))
    return { nodes, edges, selections }
  }, [services, draft, selected, t])

  return (
    <div className="h-80 overflow-hidden rounded-xl border border-line lg:h-[30rem]">
      <ReactFlow
        nodes={nodes}
        edges={edges}
        nodeTypes={nodeTypes}
        nodesDraggable={false}
        nodesConnectable={false}
        elementsSelectable={false}
        onNodeClick={(_, node) => onSelect(selections.get(node.id) ?? null)}
        onPaneClick={() => onSelect(null)}
        colorMode="dark"
        minZoom={0.2}
        proOptions={{ hideAttribution: true }}
      >
        <FitWorkflow size={nodes.length} />
        <Background variant={BackgroundVariant.Dots} gap={20} size={1.5} />
        <Controls showInteractive={false} />
      </ReactFlow>
    </div>
  )
}
