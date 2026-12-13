import type { Forbrukningsstatus, IsoVecka } from './api'

const kronorFormat = new Intl.NumberFormat('sv-SE', { style: 'currency', currency: 'SEK', maximumFractionDigits: 0 })
const timmarFormat = new Intl.NumberFormat('sv-SE', { maximumFractionDigits: 2 })

export const kronor = (belopp: number) => kronorFormat.format(belopp)
export const timmar = (t: number) => `${timmarFormat.format(t)} h`
export const procent = (p: number | null) => (p === null ? '–' : `${timmarFormat.format(p)} %`)

export const statusText: Record<Forbrukningsstatus, string> = {
  OK: 'Inom ram',
  VARNING: 'Varning',
  FORBRUKAD: 'Ramen slut',
  OVERSKRIDEN: 'Överskriden',
}

/** ISO 8601-vecka för ett datum. */
export function isoVecka(datum: Date): IsoVecka {
  const d = new Date(Date.UTC(datum.getFullYear(), datum.getMonth(), datum.getDate()))
  const dag = d.getUTCDay() || 7
  d.setUTCDate(d.getUTCDate() + 4 - dag) // torsdagen i samma vecka
  const arStart = new Date(Date.UTC(d.getUTCFullYear(), 0, 1))
  const vecka = Math.ceil(((d.getTime() - arStart.getTime()) / 86400000 + 1) / 7)
  return { ar: d.getUTCFullYear(), vecka }
}

export function aktuellManad(): string {
  const nu = new Date()
  return `${nu.getFullYear()}-${String(nu.getMonth() + 1).padStart(2, '0')}`
}
