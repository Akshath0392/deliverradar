import { useId } from 'react'
import { useTheme } from '../ThemeContext'

interface DeliverRadarLogoProps {
  size?: number
  /** Force a palette regardless of theme (e.g. on fixed-dark surfaces). */
  variant?: 'copper' | 'cobalt'
}

// DeliverRadar brand mark — segmented radar ring with an EKG pulse entering
// through the left gap and rising into an arrow that breaks out through the
// top-right gap; circuit nodes sit in the remaining gaps. Copper in light
// mode, cobalt in dark. Hand-authored geometry on a 48×48 grid.
export function DeliverRadarLogo({ size = 42, variant }: DeliverRadarLogoProps) {
  const { theme } = useTheme()
  const palette = variant ?? (theme === 'dark' ? 'cobalt' : 'copper')
  const gid = useId().replace(/[^a-zA-Z0-9_-]/g, '')
  const [from, mid, to] = palette === 'cobalt'
    ? ['#5EA8FF', '#2E7BEB', '#1C63D6']
    : ['#E2A265', '#C77B3B', '#A05A20']
  const ink = `url(#${gid})`

  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 48 48"
      aria-hidden="true"
      style={{ flexShrink: 0, overflow: 'visible', display: 'block' }}
    >
      <defs>
        <linearGradient id={gid} x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor={from} />
          <stop offset="0.55" stopColor={mid} />
          <stop offset="1" stopColor={to} />
        </linearGradient>
      </defs>
      {/* Segmented ring — wide gaps where the pulse enters (left) and the arrow exits (top-right) */}
      <g stroke={ink} strokeWidth="3" fill="none" strokeLinecap="round">
        <path d="M 41.85 17.5 A 19 19 0 0 1 39.37 35.17" />
        <path d="M 35.17 39.37 A 19 19 0 0 1 12.83 39.37" />
        <path d="M 8.63 35.17 A 19 19 0 0 1 5.74 29.24" />
        <path d="M 5 24 A 19 19 0 0 1 8.63 12.83" />
        <path d="M 12.83 8.63 A 19 19 0 0 1 35.7 9.03" />
      </g>
      {/* EKG pulse → rising trend line */}
      <path
        d="M 2.5 26.5 H 11.5 L 14.5 31 L 19 12.5 L 23.5 35.5 L 27.5 20.5 L 30 26.5 L 31.5 26.5 L 41.8 14.2"
        stroke={ink}
        strokeWidth="2.6"
        fill="none"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      {/* Arrowhead breaking out of the ring */}
      <path d="M 45.7 9.6 L 44.8 15.3 L 40.2 11.5 Z" fill={ink} />
      {/* Circuit nodes in the ring gaps and along the rise */}
      <circle cx="37.44" cy="37.44" r="1.6" fill={ink} />
      <circle cx="10.56" cy="37.44" r="1.6" fill={ink} />
      <circle cx="10.56" cy="10.56" r="1.6" fill={ink} />
      <circle cx="34" cy="19.5" r="1.2" fill={ink} />
      <circle cx="37.5" cy="15.5" r="1.2" fill={ink} />
    </svg>
  )
}
