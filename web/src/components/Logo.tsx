export default function Logo({ className = 'size-7' }: { className?: string }) {
  return (
    <svg role="img" aria-label="AREA" viewBox="0 0 32 32" className={`shrink-0 text-fg ${className}`}>
      <path
        d="M16 0H28A4 4 0 0 1 32 4V16A16 16 0 0 1 16 32H4A4 4 0 0 1 0 28V16A16 16 0 0 1 16 0Z"
        fill="currentColor"
      />
      <g fill="#0a0a0a">
        <circle cx="10.5" cy="21.5" r="3.75" />
        <path d="M13.2 18.8 18.8 13.2" stroke="#0a0a0a" strokeWidth="2.5" strokeLinecap="round" />
        <rect x="17.75" y="6.75" width="7.5" height="7.5" rx="2" />
      </g>
    </svg>
  )
}
