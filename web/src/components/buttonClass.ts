export type ButtonVariant = 'primary' | 'secondary' | 'danger' | 'ghost'
export type ButtonSize = 'sm' | 'md'

const variants: Record<ButtonVariant, string> = {
  primary: 'bg-fg text-canvas hover:bg-white',
  secondary: 'border border-line-strong bg-surface text-fg hover:bg-raised',
  danger: 'border border-danger/30 text-danger hover:bg-danger/10',
  ghost: 'text-muted hover:bg-raised hover:text-fg',
}

const sizes: Record<ButtonSize, string> = {
  sm: 'h-8 px-3 text-[13px]',
  md: 'h-10 px-4 text-sm',
}

export function buttonClass(variant: ButtonVariant = 'primary', size: ButtonSize = 'md') {
  return (
    'inline-flex shrink-0 select-none items-center justify-center gap-2 rounded-lg font-medium ' +
    'transition-[background-color,color,transform] duration-150 ease-out motion-safe:active:scale-[0.97] ' +
    `disabled:pointer-events-none disabled:opacity-50 ${variants[variant]} ${sizes[size]}`
  )
}
