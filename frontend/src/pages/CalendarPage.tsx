// El año de un vistazo: doce meses en rejilla, cada uno con sus plazos por día.
import { authorityLabel, fmt, isDated, parseDay, today } from '../lib/format'
import { useApp } from '../state/AppContext'

export function CalendarPage() {
  const { obligations } = useApp()
  const start = today()
  const months = Array.from({ length: 12 }, (_, i) => {
    const d = new Date(start.getFullYear(), start.getMonth() + i, 1)
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`
  })
  const dated = obligations
    .filter((o) => o.dueDate && (isDated(o) || o.periodicity === 'ON_EXPIRY'))
    .sort((a, b) => a.dueDate!.localeCompare(b.dueDate!))

  return (
    <div className="page">
      <header className="page__head">
        <h1>Calendario</h1>
        <p>Los plazos que caen en fin de semana o festivo ya están movidos al siguiente día hábil.</p>
      </header>
      <div className="year">
        {months.map((month) => {
          const items = dated.filter((o) => o.dueDate!.startsWith(month))
          return (
            <section key={month} className={`year__month ${items.length === 0 ? 'is-quiet' : ''}`}>
              <h2>{fmt.monthYear(month + '-01')}</h2>
              {items.length === 0 ? (
                <p className="year__empty">Sin plazos</p>
              ) : (
                <ul>
                  {items.map((o) => (
                    <li key={o.ruleCode + o.periodKey} className={o.status === 'DONE' ? 'is-done' : ''}>
                      <span className="year__day">{parseDay(o.dueDate!).getDate()}</span>
                      <span className="year__what">
                        {o.title}
                        <small>{authorityLabel(o.authority)}</small>
                      </span>
                    </li>
                  ))}
                </ul>
              )}
            </section>
          )
        })}
      </div>
    </div>
  )
}
