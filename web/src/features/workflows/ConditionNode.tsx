import { Handle, Position, type Node, type NodeProps } from '@xyflow/react'

export type ConditionNodeData = {
  label: string
  summary: string
  selected: boolean
}

export default function ConditionNode({ data }: NodeProps<Node<ConditionNodeData>>) {
  const border = data.selected ? 'border-fg' : 'border-warning/40 hover:border-warning/70'
  return (
    <div
      className={`w-60 cursor-pointer rounded-xl border bg-raised px-4 py-3 transition-colors duration-150 ${border}`}
    >
      <Handle type="target" position={Position.Left} />
      <p className="text-[11px] font-medium uppercase tracking-[0.05em] text-warning">{data.label}</p>
      <p className="mt-0.5 break-words font-medium text-fg">{data.summary}</p>
      <Handle id="true" type="source" position={Position.Top} />
      <Handle id="false" type="source" position={Position.Bottom} />
    </div>
  )
}
