import { useEffect, useState } from 'react'
import { api, type UppdragDetalj } from '../api'
import { kronor, timmar } from '../format'
import { Forbrukningsmatare } from './Forbrukningsmatare'
import { NyKursFormular } from './NyKursFormular'

interface Props {
  id: number
  uppdateringar: number
  onAndrad: () => void
}

export function UppdragDetaljvy({ id, uppdateringar, onAndrad }: Props) {
  const [detalj, setDetalj] = useState<UppdragDetalj | null>(null)
  const [fel, setFel] = useState<string | null>(null)

  useEffect(() => {
    api.uppdragDetalj(id).then(setDetalj, (e: Error) => setFel(e.message))
  }, [id, uppdateringar])

  if (fel) return <p className="fel">{fel}</p>
  if (!detalj) return <p>Laddar…</p>

  const { uppdrag, tidrapporter } = detalj

  async function taBort(tidrapportId: number) {
    try {
      await api.taBortTidrapport(tidrapportId)
      onAndrad()
    } catch (e) {
      setFel((e as Error).message)
    }
  }

  return (
    <section className="kort">
      <h2>
        {uppdrag.kund}: {uppdrag.namn}
      </h2>
      <p className="dampad">
        {uppdrag.startdatum} – {uppdrag.slutdatum} · ram {kronor(uppdrag.forbrukning.avtalatBelopp)}, förbrukat{' '}
        {kronor(uppdrag.forbrukning.forbrukatBelopp)}
      </p>
      <Forbrukningsmatare forbrukning={uppdrag.forbrukning} />

      <h3>Kurser</h3>
      {uppdrag.kurser.length === 0 ? (
        <p className="tomt">Inga kurser ännu.</p>
      ) : (
        <table className="tabell kompakt">
          <thead>
            <tr>
              <th>Kurs</th>
              <th className="tal">Timpris</th>
              <th className="tal">Ram</th>
              <th>Förbrukat mot avtalat</th>
            </tr>
          </thead>
          <tbody>
            {uppdrag.kurser.map((k) => (
              <tr key={k.id}>
                <td>{k.namn}</td>
                <td className="tal">{kronor(k.timpris)}</td>
                <td className="tal">{kronor(k.forbrukning.avtalatBelopp)}</td>
                <td className="matare-cell">
                  <Forbrukningsmatare forbrukning={k.forbrukning} />
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <NyKursFormular uppdragId={uppdrag.id} onSkapad={onAndrad} />

      <h3>Registrerade timmar</h3>
      {tidrapporter.length === 0 ? (
        <p className="tomt">Inga timmar registrerade.</p>
      ) : (
        <table className="tabell kompakt">
          <thead>
            <tr>
              <th>Vecka</th>
              <th>Konsult</th>
              <th>Kurs</th>
              <th className="tal">Timmar</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {tidrapporter.map((t) => (
              <tr key={t.id}>
                <td>
                  {t.ar} v.{t.vecka}
                </td>
                <td>{t.konsultNamn}</td>
                <td>{t.kursNamn}</td>
                <td className="tal">{timmar(t.timmar)}</td>
                <td className="tal">
                  <button className="lank" onClick={() => taBort(t.id)}>
                    Ta bort
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </section>
  )
}
