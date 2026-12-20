import {
  useId,
  type ButtonHTMLAttributes,
  type InputHTMLAttributes,
  type ReactNode,
  type SelectHTMLAttributes,
  type TextareaHTMLAttributes,
} from 'react'
import { buttonClass, type ButtonSize, type ButtonVariant } from './buttonClass'

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: ButtonVariant
  size?: ButtonSize
  loading?: boolean
}

export function Button({ variant, size, loading = false, disabled, className = '', children, ...props }: ButtonProps) {
  return (
    <button
      {...props}
      disabled={disabled === true || loading}
      aria-busy={loading || undefined}
      className={`${buttonClass(variant, size)} ${className}`}
    >
      {loading && (
        <span aria-hidden className="size-3.5 animate-spin rounded-full border-2 border-current border-r-transparent" />
      )}
      {children}
    </button>
  )
}

const control =
  'w-full rounded-lg border border-line-strong bg-canvas px-3 text-base text-fg placeholder:text-subtle ' +
  'transition-colors duration-150 hover:border-subtle focus:border-fg focus-visible:outline-none sm:text-sm'

function Labelled({ id, label, children }: { id: string; label: string; children: ReactNode }) {
  return (
    <div className="flex flex-col gap-1.5">
      <label htmlFor={id} className="text-[13px] font-medium text-muted">
        {label}
      </label>
      {children}
    </div>
  )
}

export function TextField({ label, ...props }: InputHTMLAttributes<HTMLInputElement> & { label: string }) {
  const id = useId()
  return (
    <Labelled id={id} label={label}>
      <input id={id} {...props} className={`${control} h-10`} />
    </Labelled>
  )
}

export function TextArea({ label, ...props }: TextareaHTMLAttributes<HTMLTextAreaElement> & { label: string }) {
  const id = useId()
  return (
    <Labelled id={id} label={label}>
      <textarea id={id} rows={4} {...props} className={`${control} py-2`} />
    </Labelled>
  )
}

export function SelectField({
  label,
  children,
  ...props
}: SelectHTMLAttributes<HTMLSelectElement> & { label: string }) {
  const id = useId()
  return (
    <Labelled id={id} label={label}>
      <select id={id} {...props} className={`${control} h-10`}>
        {children}
      </select>
    </Labelled>
  )
}

interface SwitchProps {
  label?: string
  checked: boolean
  onChange: (checked: boolean) => void
  accessibleLabel?: string
}

export function Switch({ label, checked, onChange, accessibleLabel }: SwitchProps) {
  return (
    <label className="inline-flex cursor-pointer select-none items-center gap-2.5 text-sm text-muted">
      <input
        type="checkbox"
        role="switch"
        className="peer sr-only"
        checked={checked}
        aria-label={accessibleLabel}
        onChange={(event) => onChange(event.target.checked)}
      />
      <span
        aria-hidden
        className="relative h-5 w-9 shrink-0 rounded-full bg-line-strong transition-colors duration-150
        after:absolute after:left-0.5 after:top-0.5 after:size-4 after:rounded-full after:bg-muted
        after:transition-transform after:duration-150 after:ease-out
        peer-checked:bg-accent peer-checked:after:translate-x-4 peer-checked:after:bg-canvas
        peer-focus-visible:outline peer-focus-visible:outline-2 peer-focus-visible:outline-offset-2 peer-focus-visible:outline-fg"
      />
      {label}
    </label>
  )
}

const badgeTones = {
  neutral: 'bg-raised text-muted',
  success: 'bg-accent/10 text-accent',
  danger: 'bg-danger/10 text-danger',
  warning: 'bg-warning/10 text-warning',
}

export function Badge({ tone = 'neutral', children }: { tone?: keyof typeof badgeTones; children: ReactNode }) {
  return (
    <span
      className={`inline-flex h-6 w-fit max-w-full items-center gap-1.5 rounded-md px-2 text-xs font-medium ${badgeTones[tone]}`}
    >
      <span aria-hidden className="size-1.5 shrink-0 rounded-full bg-current" />
      <span className="truncate">{children}</span>
    </span>
  )
}

const alertTones = {
  danger: 'border-danger/25 bg-danger/[0.06] text-danger',
  warning: 'border-warning/25 bg-warning/[0.06] text-warning',
  success: 'border-accent/25 bg-accent/[0.06] text-accent',
}

export function Alert({ tone = 'danger', children }: { tone?: keyof typeof alertTones; children: ReactNode }) {
  return (
    <div
      role={tone === 'danger' ? 'alert' : undefined}
      className={`rounded-lg border px-4 py-3 text-sm ${alertTones[tone]}`}
    >
      {children}
    </div>
  )
}

export function Panel({ className = '', children }: { className?: string; children: ReactNode }) {
  return <div className={`rounded-xl border border-line bg-surface ${className}`}>{children}</div>
}

export function PageHeader({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="flex flex-wrap items-end justify-between gap-4">
      <h1 className="text-2xl font-semibold leading-tight tracking-[-0.02em] text-fg">{title}</h1>
      {children}
    </div>
  )
}
