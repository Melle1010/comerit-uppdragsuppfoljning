import type { Uppdrag } from '../api'
import { kronor, timmar } from '../format'
import { Forbrukningsmatare } from './Forbrukningsmatare'

interface Props {
  uppdrag: Uppdrag[]
  valt: number | null
  onValj: (id: number) => void
}

export function Uppdragslista({ uppdrag, valt, onValj }: Props) {
  if (uppdrag.length === 0) {
    return <p className="tomt">Inga uppdrag ännu. Lägg upp ett nedan.</p>
  }
  const varningar = uppdrag.filter((u) => u.forbrukning.status !== 'OK').length
  return (
    <>
      {varningar > 0 && (
        <p className="sammanfattning">
          <strong>{varningar}</strong> av {uppdrag.length} uppdrag har passerat varningsgränsen på 80 %.
        </p>
      )}
      <table className="tabell">
        <thead>
          <tr>
            <th>Kund och uppdrag</th>
            <th>Period</th>
            <th className="tal">Ram</th>
            <th className="tal">Kvar</th>
            <th>Förbrukat mot avtalat</th>
          </tr>
        </thead>
        <tbody>
          {uppdrag.map((u) => (
            <tr
              key={u.id}
              className={u.id === valt ? 'vald klickbar' : 'klickbar'}
              onClick={() => onValj(u.id)}
            >
              <td>
                <div className="kund">{u.kund}</div>
                <div>{u.namn}</div>
              </td>
              <td className="period">
                {u.startdatum} – {u.slutdatum}
              </td>
              <td className="tal">
                <div>{timmar(u.forbrukning.avtaladeTimmar)}</div>
                <div className="dampad">{kronor(u.forbrukning.avtalatBelopp)}</div>
              </td>
              <td className="tal">
                <div>{timmar(u.forbrukning.kvarTimmar)}</div>
                <div className="dampad">{kronor(u.forbrukning.avtalatBelopp - u.forbrukning.forbrukatBelopp)}</div>
              </td>
              <td className="matare-cell">
                <Forbrukningsmatare forbrukning={u.forbrukning} />
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  )
}
