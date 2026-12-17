// Fila de obligación: fecha, qué hay que hacer y ante quién, y en qué punto está.
import type { Obligation } from '../api/types'
import { authorityLabel, dueLabel, periodLabel } from '../lib/format'
import { DateLeaf } from './DateLeaf'
import { Stamp } from './Stamp'

/** compact: versión para columnas estrechas, sin hoja de fecha ni periodo. */
export function ObligationRow({ o, compact = false }: { o: Obligation; compact?: boolean }) {
  const done = o.status === 'DONE'
  const period = periodLabel(o)
  return (
    <li className={`row row--${o.status.toLowerCase()} ${compact ? 'row--compact' : ''}`}>
      {!compact && (o.dueDate ? <DateLeaf iso={o.dueDate} done={done} /> : <span className="leaf leaf--empty" aria-hidden="true" />)}
      <div className="row__body">
        <p className="row__title">{o.title}</p>
        <p className="row__meta">
          <span>{authorityLabel(o.authority)}</span>
          {period && !compact && <span>{period}</span>}
        </p>
      </div>
      <div className="row__state">
        {done && o.doneOn ? <Stamp on={o.doneOn} /> : <RowState o={o} />}
      </div>
    </li>
  )
}

function RowState({ o }: { o: Obligation }) {
  if (o.status === 'IN_PROGRESS') return <span className="pill pill--progress">En preparación</span>
  if (o.status === 'NOT_COVERED') return <span className="pill pill--gap">Sin cubrir aún</span>
  if (!o.dueDate) return <span className="row__hint">{o.periodicity === 'ON_EXPIRY' ? 'Falta la fecha de caducidad' : 'Permanente'}</span>
  return <span className={`row__due ${o.status === 'OVERDUE' ? 'is-overdue' : ''}`}>{dueLabel(o.dueDate)}</span>
}
