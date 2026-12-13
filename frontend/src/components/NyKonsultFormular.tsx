import { useState, type FormEvent } from 'react'
import { api } from '../api'

export function NyKonsultFormular({ onSkapad }: { onSkapad: () => void }) {
  const [namn, setNamn] = useState('')
  const [fel, setFel] = useState<string | null>(null)

  async function skicka(e: FormEvent) {
    e.preventDefault()
    setFel(null)
    try {
      await api.skapaKonsult(namn)
      setNamn('')
      onSkapad()
    } catch (err) {
      setFel((err as Error).message)
    }
  }

  return (
    <form className="kort formular" onSubmit={skicka}>
      <h2>Ny konsult</h2>
      <div className="rad">
        <label>
          Namn
          <input required value={namn} onChange={(e) => setNamn(e.target.value)} />
        </label>
      </div>
      <button type="submit">Lägg till konsult</button>
      {fel && <p className="fel">{fel}</p>}
    </form>
  )
}
