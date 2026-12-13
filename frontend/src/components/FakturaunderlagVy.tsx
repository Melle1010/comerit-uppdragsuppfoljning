import { useEffect, useState } from 'react'
import { api, type Fakturaunderlag } from '../api'
import { aktuellManad, kronor, timmar } from '../format'
import { Statusetikett } from './Statusetikett'

export function FakturaunderlagVy() {
  const [manad, setManad] = useState(aktuellManad())
  const [underlag, setUnderlag] = useState<Fakturaunderlag | null>(null)
  const [fel, setFel] = useState<string | null>(null)

  useEffect(() => {
    if (!manad) return
    setFel(null)
    api.fakturaunderlag(manad).then(setUnderlag, (e: Error) => setFel(e.message))
  }, [manad])

  return (
    <section className="kort">
      <div className="rubrikrad">
        <h2>Fakturaunderlag</h2>
        <label className="inline">
          Månad
          <input type="month" value={manad} onChange={(e) => setManad(e.target.value)} />
        </label>
      </div>
      {fel && <p className="fel">{fel}</p>}
      {underlag && (
        <>
          <p className="dampad">
            Veckor som räknas till månaden (veckans torsdag ligger i månaden):{' '}
            {underlag.veckor.map((v) => `v.${v.vecka}`).join(', ')}
          </p>
          {underlag.uppdrag.length === 0 ? (
            <p className="tomt">Inga registrerade timmar den här månaden.</p>
          ) : (
            <table className="tabell">
              <thead>
                <tr>
                  <th>Uppdrag / konsult</th>
                  <th className="tal">Timmar</th>
                  <th className="tal">Timpris</th>
                  <th className="tal">Belopp</th>
                </tr>
              </thead>
              {underlag.uppdrag.map((u) => (
                <tbody key={u.uppdragId}>
                  <tr className="grupprubrik">
                    <td colSpan={4}>
                      {u.kund}: {u.namn} <Statusetikett status={u.statusVidManadensSlut} />
                    </td>
                  </tr>
                  {u.rader.map((r) => (
                    <tr key={r.konsultId}>
                      <td className="indrag">{r.konsultNamn}</td>
                      <td className="tal">{timmar(r.timmar)}</td>
                      <td className="tal">{kronor(u.timpris)}</td>
                      <td className="tal">{kronor(r.belopp)}</td>
                    </tr>
                  ))}
                  <tr className="summa">
                    <td>Summa {u.namn}</td>
                    <td className="tal">{timmar(u.summaTimmar)}</td>
                    <td />
                    <td className="tal">{kronor(u.summaBelopp)}</td>
                  </tr>
                </tbody>
              ))}
              <tfoot>
                <tr className="total">
                  <td>Totalt {underlag.manad}</td>
                  <td className="tal">{timmar(underlag.totalTimmar)}</td>
                  <td />
                  <td className="tal">{kronor(underlag.totalBelopp)}</td>
                </tr>
              </tfoot>
            </table>
          )}
          <p className="dampad">
            Belopp exklusive moms. Alla registrerade timmar tas med, även timmar över ramen. Status visar ramen vid
            månadens slut.
          </p>
        </>
      )}
    </section>
  )
}
