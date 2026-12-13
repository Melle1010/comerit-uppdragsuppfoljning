import { useState, type FormEvent } from 'react'
import { api, type Konsult, type Uppdrag } from '../api'
import { isoVecka } from '../format'

interface Props {
  uppdrag: Uppdrag[]
  konsulter: Konsult[]
  onRegistrerad: (uppdragId: number) => void
}

export function RegistreraTimmarFormular({ uppdrag, konsulter, onRegistrerad }: Props) {
  const nu = isoVecka(new Date())
  const [kursId, setKursId] = useState('')
  const [konsultId, setKonsultId] = useState('')
  const [ar, setAr] = useState(String(nu.ar))
  const [vecka, setVecka] = useState(String(nu.vecka))
  const [antal, setAntal] = useState('')
  const [meddelande, setMeddelande] = useState<{ text: string; fel: boolean } | null>(null)

  async function skicka(e: FormEvent) {
    e.preventDefault()
    setMeddelande(null)
    try {
      await api.registreraTimmar({
        kursId: Number(kursId),
        konsultId: Number(konsultId),
        ar: Number(ar),
        vecka: Number(vecka),
        timmar: Number(antal.replace(',', '.')),
      })
      setMeddelande({ text: `Sparat: ${antal} h vecka ${vecka}.`, fel: false })
      setAntal('')
      const uppdragForKurs = uppdrag.find((u) => u.kurser.some((k) => k.id === Number(kursId)))
      if (uppdragForKurs) onRegistrerad(uppdragForKurs.id)
    } catch (err) {
      setMeddelande({ text: (err as Error).message, fel: true })
    }
  }

  return (
    <form className="kort formular" onSubmit={skicka}>
      <h2>Registrera timmar</h2>
      <p className="dampad">
        Timmar registreras per kurs. En rad per konsult, kurs och vecka. Registrerar du samma vecka igen ersätts
        timmarna. En konsult kan ha timmar på flera kurser samma vecka.
      </p>
      <label>
        Kurs
        <select required value={kursId} onChange={(e) => setKursId(e.target.value)}>
          <option value="">Välj kurs</option>
          {uppdrag
            .filter((u) => u.kurser.length > 0)
            .map((u) => (
              <optgroup key={u.id} label={`${u.kund}: ${u.namn}`}>
                {u.kurser.map((k) => (
                  <option key={k.id} value={k.id}>
                    {k.namn}
                  </option>
                ))}
              </optgroup>
            ))}
        </select>
      </label>
      <label>
        Konsult
        <select required value={konsultId} onChange={(e) => setKonsultId(e.target.value)}>
          <option value="">Välj konsult</option>
          {konsulter.map((k) => (
            <option key={k.id} value={k.id}>
              {k.namn}
            </option>
          ))}
        </select>
      </label>
      <div className="rad">
        <label>
          År
          <input type="number" required min={2000} max={2100} value={ar} onChange={(e) => setAr(e.target.value)} />
        </label>
        <label>
          Vecka
          <input type="number" required min={1} max={53} value={vecka} onChange={(e) => setVecka(e.target.value)} />
        </label>
        <label>
          Timmar
          <input
            required
            inputMode="decimal"
            pattern="[0-9]+([.,][0-9]{1,2})?"
            title="T.ex. 8 eller 7,5"
            value={antal}
            onChange={(e) => setAntal(e.target.value)}
          />
        </label>
      </div>
      <button type="submit">Spara timmar</button>
      {meddelande && <p className={meddelande.fel ? 'fel' : 'ok'}>{meddelande.text}</p>}
    </form>
  )
}
