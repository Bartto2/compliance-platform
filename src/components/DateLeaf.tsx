// Hoja de taco de calendario: el día en grande, como en el calendario de pared de la consulta.
import { daysUntil, fmt } from '../lib/format'

interface Props {
  iso: string
  done?: boolean
}

export function DateLeaf({ iso, done = false }: Props) {
  const days = daysUntil(iso)
  const urgency = done ? 'done' : days < 0 ? 'overdue' : days <= 15 ? 'soon' : 'later'
  return (
    <time className={`leaf leaf--${urgency}`} dateTime={iso}>
      <span className="leaf__weekday">{fmt.weekday(iso)}</span>
      <span className="leaf__day">{fmt.day(iso)}</span>
      <span className="leaf__month">{fmt.shortMonth(iso)}</span>
    </time>
  )
}
