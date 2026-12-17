// Documentos que caducan (seguro, autorización sanitaria, certificado digital…).
// Hasta que exista document-service, las fechas que se añaden aquí se quedan en el navegador.
import { useState } from 'react'
import { daysUntil, dueLabel, fmt, isExpiry } from '../lib/format'
import { useApp } from '../state/AppContext'

export function DocumentsPage() {
  const { obligations } = useApp()
  const [dates, setDates] = useState<Record<string, string>>({})
  const expiries = obligations.filter(isExpiry)

  return (
    <div className="page">
      <header className="page__head">
        <h1>Documentos y caducidades</h1>
        <p>Con la fecha de caducidad de cada documento, te avisamos 30 días antes de que venza.</p>
      </header>

      <ul className="docs">
        {expiries.map((o) => {
          const date = o.dueDate ?? dates[o.ruleCode]
          const urgent = date && daysUntil(date) <= 30
          return (
            <li key={o.ruleCode} className={`doc ${urgent ? 'is-urgent' : ''}`}>
              <div>
                <p className="doc__title">{o.title}</p>
                <p className="doc__when">
                  {!date ? 'Sin fecha: añádela para recibir el aviso' : urgent ? `${dueLabel(date)} · caduca el ${fmt.dayMonth(date)}` : `Caduca el ${fmt.dayMonth(date)} de ${date.slice(0, 4)}`}
                </p>
              </div>
              {!o.dueDate && (
                <label className="doc__input">
                  <span>Fecha de caducidad</span>
                  <input type="date" value={dates[o.ruleCode] ?? ''}
                         onChange={(e) => setDates({ ...dates, [o.ruleCode]: e.target.value })} />
                </label>
              )}
            </li>
          )
        })}
      </ul>
      {expiries.length === 0 && <p className="empty">Tu actividad no tiene documentos con caducidad registrados.</p>}
    </div>
  )
}
