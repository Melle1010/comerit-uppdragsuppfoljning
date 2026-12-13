import { useState, type FormEvent } from 'react'
import { api } from '../api'

export function NyttUppdragFormular({ onSkapat }: { onSkapat: () => void }) {
  const [kund, setKund] = useState('')
  const [namn, setNamn] = useState('')
  const [startdatum, setStartdatum] = useState('')
  const [slutdatum, setSlutdatum] = useState('')
  const [avtaladeTimmar, setAvtaladeTimmar] = useState('')
  const [timpris, setTimpris] = useState('')
  const [fel, setFel] = useState<string | null>(null)

  async function skicka(e: FormEvent) {
    e.preventDefault()
    setFel(null)
    try {
      await api.skapaUppdrag({
        kund,
        namn,
        startdatum,
        slutdatum,
        avtaladeTimmar: Number(avtaladeTimmar),
        timpris: Number(timpris),
      })
      setKund('')
      setNamn('')
      setStartdatum('')
      setSlutdatum('')
      setAvtaladeTimmar('')
      setTimpris('')
      onSkapat()
    } catch (err) {
      setFel((err as Error).message)
    }
  }

  return (
    <form className="kort formular" onSubmit={skicka}>
      <h2>Nytt uppdrag</h2>
      <div className="rad">
        <label>
          Kund (skola)
          <input required value={kund} onChange={(e) => setKund(e.target.value)} />
        </label>
        <label>
          Uppdrag
          <input required value={namn} onChange={(e) => setNamn(e.target.value)} />
        </label>
      </div>
      <div className="rad">
        <label>
          Startdatum
          <input type="date" required value={startdatum} onChange={(e) => setStartdatum(e.target.value)} />
        </label>
        <label>
          Slutdatum
          <input type="date" required value={slutdatum} onChange={(e) => setSlutdatum(e.target.value)} />
        </label>
      </div>
      <div className="rad">
        <label>
          Avtalade timmar
          <input type="number" required min={0.5} step={0.5} value={avtaladeTimmar} onChange={(e) => setAvtaladeTimmar(e.target.value)} />
        </label>
        <label>
          Timpris (kr, exkl. moms)
          <input type="number" required min={0} step={1} value={timpris} onChange={(e) => setTimpris(e.target.value)} />
        </label>
      </div>
      <button type="submit">Lägg upp uppdrag</button>
      {fel && <p className="fel">{fel}</p>}
    </form>
  )
}
