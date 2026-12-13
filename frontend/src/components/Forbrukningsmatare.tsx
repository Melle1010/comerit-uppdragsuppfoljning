import type { Forbrukning } from '../api'
import { procent, statusText, timmar } from '../format'

/** Stapel och status för förbrukat mot avtalat. */
export function Forbrukningsmatare({ forbrukning }: { forbrukning: Forbrukning }) {
  const andel = forbrukning.procent ?? 100
  return (
    <div className="matare">
      <div className="matare-stapel" role="img" aria-label={`${procent(forbrukning.procent)} förbrukat`}>
        <div
          className={`matare-fyllnad status-${forbrukning.status}`}
          style={{ width: `${Math.min(andel, 100)}%` }}
        />
        <div className="matare-varningslinje" title="Varning vid 80 %" />
      </div>
      <div className="matare-text">
        <span className={`etikett status-${forbrukning.status}`}>{statusText[forbrukning.status]}</span>
        <span>
          {timmar(forbrukning.forbrukadeTimmar)} av {timmar(forbrukning.avtaladeTimmar)} ({procent(forbrukning.procent)})
        </span>
      </div>
    </div>
  )
}
