import { useCallback, useEffect, useState } from 'react'
import { api, type Konsult, type Uppdrag } from './api'
import { FakturaunderlagVy } from './components/FakturaunderlagVy'
import { NyKonsultFormular } from './components/NyKonsultFormular'
import { NyttUppdragFormular } from './components/NyttUppdragFormular'
import { RegistreraTimmarFormular } from './components/RegistreraTimmarFormular'
import { UppdragDetaljvy } from './components/UppdragDetaljvy'
import { Uppdragslista } from './components/Uppdragslista'

type Flik = 'uppdrag' | 'timmar' | 'faktura'

const flikar: { id: Flik; text: string }[] = [
  { id: 'uppdrag', text: 'Uppdrag' },
  { id: 'timmar', text: 'Registrera timmar' },
  { id: 'faktura', text: 'Fakturaunderlag' },
]

export default function App() {
  const [flik, setFlik] = useState<Flik>('uppdrag')
  const [uppdrag, setUppdrag] = useState<Uppdrag[]>([])
  const [konsulter, setKonsulter] = useState<Konsult[]>([])
  const [valt, setValt] = useState<number | null>(null)
  const [uppdateringar, setUppdateringar] = useState(0)
  const [fel, setFel] = useState<string | null>(null)

  const ladda = useCallback(() => {
    Promise.all([api.uppdrag(), api.konsulter()])
      .then(([u, k]) => {
        setUppdrag(u)
        setKonsulter(k)
        setFel(null)
      })
      .catch((e: Error) => setFel(`Kunde inte hämta data: ${e.message}`))
    setUppdateringar((n) => n + 1)
  }, [])

  useEffect(ladda, [ladda])

  return (
    <div className="sida">
      <header>
        <h1>Comerit uppdragsuppföljning</h1>
        <nav>
          {flikar.map((f) => (
            <button key={f.id} className={flik === f.id ? 'flik aktiv' : 'flik'} onClick={() => setFlik(f.id)}>
              {f.text}
            </button>
          ))}
        </nav>
      </header>

      <main>
        {fel && <p className="fel">{fel}</p>}

        {flik === 'uppdrag' && (
          <>
            <section className="kort">
              <h2>Uppdrag</h2>
              <Uppdragslista uppdrag={uppdrag} valt={valt} onValj={setValt} />
            </section>
            {valt !== null && <UppdragDetaljvy id={valt} uppdateringar={uppdateringar} onAndrad={ladda} />}
            <NyttUppdragFormular onSkapat={ladda} />
          </>
        )}

        {flik === 'timmar' && (
          <>
            <RegistreraTimmarFormular
              uppdrag={uppdrag}
              konsulter={konsulter}
              onRegistrerad={(id) => {
                setValt(id)
                ladda()
              }}
            />
            <NyKonsultFormular onSkapad={ladda} />
          </>
        )}

        {flik === 'faktura' && <FakturaunderlagVy />}
      </main>
    </div>
  )
}
