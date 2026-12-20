import { Handle, Position, type Node, type NodeProps } from '@xyflow/react'

export type StepNodeData = {
  kind: 'trigger' | 'reaction'
  label: string
  title: string
  subtitle: string
  stepId: string | null
  selected: boolean
}

export default function StepNode({ data }: NodeProps<Node<StepNodeData>>) {
  const border = data.selected ? 'border-fg' : 'border-line-strong hover:border-subtle'
  return (
    <div
      className={`w-60 cursor-pointer rounded-xl border bg-raised px-4 py-3 transition-colors duration-150 ${border}`}
    >
      {data.kind === 'reaction' && <Handle type="target" position={Position.Left} />}
      <div className="flex items-center justify-between gap-2">
        <p
          className={`text-[11px] font-medium uppercase tracking-[0.05em] ${data.kind === 'trigger' ? 'text-accent' : 'text-muted'}`}
        >
          {data.label}
        </p>
        {data.stepId && <code className="truncate font-mono text-[11px] text-subtle">{data.stepId}</code>}
      </div>
      <p className="mt-0.5 font-medium text-fg">{data.title}</p>
      <p className="text-[13px] text-muted">{data.subtitle}</p>
      <Handle type="source" position={Position.Right} />
    </div>
  )
}
