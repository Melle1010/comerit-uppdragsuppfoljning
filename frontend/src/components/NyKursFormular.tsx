import { useState, type FormEvent } from 'react'
import { api } from '../api'

export function NyKursFormular({ uppdragId, onSkapad }: { uppdragId: number; onSkapad: () => void }) {
  const [namn, setNamn] = useState('')
  const [avtaladeTimmar, setAvtaladeTimmar] = useState('')
  const [timpris, setTimpris] = useState('')
  const [fel, setFel] = useState<string | null>(null)

  async function skicka(e: FormEvent) {
    e.preventDefault()
    setFel(null)
    try {
      await api.skapaKurs(uppdragId, { namn, avtaladeTimmar: Number(avtaladeTimmar), timpris: Number(timpris) })
      setNamn('')
      setAvtaladeTimmar('')
      setTimpris('')
      onSkapad()
    } catch (err) {
      setFel((err as Error).message)
    }
  }

  return (
    <form className="formular inbaddad" onSubmit={skicka}>
      <h3>Lägg till kurs</h3>
      <div className="rad">
        <label>
          Kursnamn
          <input required value={namn} onChange={(e) => setNamn(e.target.value)} />
        </label>
        <label>
          Avtalade timmar
          <input type="number" required min={0.5} step={0.5} value={avtaladeTimmar} onChange={(e) => setAvtaladeTimmar(e.target.value)} />
        </label>
        <label>
          Timpris (kr, exkl. moms)
          <input type="number" required min={0} step={1} value={timpris} onChange={(e) => setTimpris(e.target.value)} />
        </label>
      </div>
      <button type="submit">Lägg till kurs</button>
      {fel && <p className="fel">{fel}</p>}
    </form>
  )
}
