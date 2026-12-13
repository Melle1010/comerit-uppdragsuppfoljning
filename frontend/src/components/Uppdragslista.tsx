import type { Forbrukning, Uppdrag } from '../api'
import { kronor, timmar } from '../format'
import { Forbrukningsmatare } from './Forbrukningsmatare'

interface Props {
  uppdrag: Uppdrag[]
  valt: number | null
  onValj: (id: number) => void
}

function RamCeller({ f }: { f: Forbrukning }) {
  return (
    <>
      <td className="tal">
        <div>{timmar(f.avtaladeTimmar)}</div>
        <div className="dampad">{kronor(f.avtalatBelopp)}</div>
      </td>
      <td className="tal">
        <div>{timmar(f.kvarTimmar)}</div>
        <div className="dampad">{kronor(f.avtalatBelopp - f.forbrukatBelopp)}</div>
      </td>
      <td className="matare-cell">
        <Forbrukningsmatare forbrukning={f} />
      </td>
    </>
  )
}

export function Uppdragslista({ uppdrag, valt, onValj }: Props) {
  if (uppdrag.length === 0) {
    return <p className="tomt">Inga uppdrag ännu. Lägg upp ett nedan.</p>
  }
  const allaKurser = uppdrag.flatMap((u) => u.kurser)
  const varningar = allaKurser.filter((k) => k.forbrukning.status !== 'OK').length
  return (
    <>
      {varningar > 0 && (
        <p className="sammanfattning">
          <strong>{varningar}</strong> av {allaKurser.length} kurser har passerat varningsgränsen på 80 %.
        </p>
      )}
      <table className="tabell">
        <thead>
          <tr>
            <th>Kund, uppdrag och kurser</th>
            <th>Period</th>
            <th className="tal">Ram</th>
            <th className="tal">Kvar</th>
            <th>Förbrukat mot avtalat</th>
          </tr>
        </thead>
        {uppdrag.map((u) => (
          <tbody
            key={u.id}
            className={u.id === valt ? 'uppdragsgrupp vald klickbar' : 'uppdragsgrupp klickbar'}
            onClick={() => onValj(u.id)}
          >
            <tr className="uppdragsrad">
              <td>
                <div className="kund">{u.kund}</div>
                <div>{u.namn}</div>
              </td>
              <td className="period">
                {u.startdatum} – {u.slutdatum}
              </td>
              <RamCeller f={u.forbrukning} />
            </tr>
            {u.kurser.length === 0 && (
              <tr className="kursrad">
                <td colSpan={5} className="indrag tomt">
                  Inga kurser ännu. Öppna uppdraget och lägg till en kurs.
                </td>
              </tr>
            )}
            {u.kurser.map((k) => (
              <tr key={k.id} className="kursrad">
                <td className="indrag" colSpan={2}>
                  {k.namn} <span className="dampad">· {kronor(k.timpris)}/h</span>
                </td>
                <RamCeller f={k.forbrukning} />
              </tr>
            ))}
          </tbody>
        ))}
      </table>
    </>
  )
}
