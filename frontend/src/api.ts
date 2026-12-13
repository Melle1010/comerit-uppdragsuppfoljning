export type Forbrukningsstatus = 'OK' | 'VARNING' | 'FORBRUKAD' | 'OVERSKRIDEN'

export interface Forbrukning {
  avtaladeTimmar: number
  forbrukadeTimmar: number
  kvarTimmar: number
  avtalatBelopp: number
  forbrukatBelopp: number
  procent: number | null
  status: Forbrukningsstatus
}

export interface Konsult {
  id: number
  namn: string
}

export interface Uppdrag {
  id: number
  kund: string
  namn: string
  startdatum: string
  slutdatum: string
  timpris: number
  forbrukning: Forbrukning
}

export interface Tidrapport {
  id: number
  uppdragId: number
  konsultId: number
  konsultNamn: string
  ar: number
  vecka: number
  timmar: number
}

export interface UppdragDetalj {
  uppdrag: Uppdrag
  tidrapporter: Tidrapport[]
}

export interface IsoVecka {
  ar: number
  vecka: number
}

export interface KonsultRad {
  konsultId: number
  konsultNamn: string
  timmar: number
  belopp: number
}

export interface UppdragUnderlag {
  uppdragId: number
  kund: string
  namn: string
  timpris: number
  rader: KonsultRad[]
  summaTimmar: number
  summaBelopp: number
  statusVidManadensSlut: Forbrukningsstatus
}

export interface Fakturaunderlag {
  manad: string
  veckor: IsoVecka[]
  uppdrag: UppdragUnderlag[]
  totalTimmar: number
  totalBelopp: number
}

export interface NyttUppdrag {
  kund: string
  namn: string
  startdatum: string
  slutdatum: string
  avtaladeTimmar: number
  timpris: number
}

export interface RegistreraTimmar {
  uppdragId: number
  konsultId: number
  ar: number
  vecka: number
  timmar: number
}

async function anropa<T>(url: string, init?: RequestInit): Promise<T> {
  const svar = await fetch(url, {
    ...init,
    headers: { 'Content-Type': 'application/json', ...init?.headers },
  })
  if (!svar.ok) {
    let meddelande = `Något gick fel (${svar.status})`
    try {
      const fel = await svar.json()
      if (fel?.meddelande) meddelande = fel.meddelande
    } catch {
      // Svaret var inte JSON, behåll standardmeddelandet.
    }
    throw new Error(meddelande)
  }
  return svar.status === 204 ? (undefined as T) : svar.json()
}

export const api = {
  uppdrag: () => anropa<Uppdrag[]>('/api/uppdrag'),
  uppdragDetalj: (id: number) => anropa<UppdragDetalj>(`/api/uppdrag/${id}`),
  skapaUppdrag: (nytt: NyttUppdrag) =>
    anropa<Uppdrag>('/api/uppdrag', { method: 'POST', body: JSON.stringify(nytt) }),
  konsulter: () => anropa<Konsult[]>('/api/konsulter'),
  skapaKonsult: (namn: string) =>
    anropa<Konsult>('/api/konsulter', { method: 'POST', body: JSON.stringify({ namn }) }),
  registreraTimmar: (r: RegistreraTimmar) =>
    anropa<{ id: number }>('/api/tidrapporter', { method: 'POST', body: JSON.stringify(r) }),
  taBortTidrapport: (id: number) => anropa<void>(`/api/tidrapporter/${id}`, { method: 'DELETE' }),
  fakturaunderlag: (manad: string) =>
    anropa<Fakturaunderlag>(`/api/fakturaunderlag?manad=${encodeURIComponent(manad)}`),
}
