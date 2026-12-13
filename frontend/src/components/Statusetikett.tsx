import type { Forbrukningsstatus } from '../api'
import { statusText } from '../format'

export function Statusetikett({ status }: { status: Forbrukningsstatus }) {
  return <span className={`etikett status-${status}`}>{statusText[status]}</span>
}
