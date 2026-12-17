// Administración (solo platform-admin): cartera de todos los clientes de la plataforma.
// Responde a "¿qué cliente necesita algo antes?" sin entrar en cada uno.
import { useNavigate } from 'react-router-dom'
import type { Company, Obligation } from '../../api/types'
import { DateLeaf } from '../../components/DateLeaf'
import { daysUntil, sectorLabel } from '../../lib/format'
import { useApp } from '../../state/AppContext'

interface Summary {
  company: Company
  overdue: number
  soon: number
  gaps: number
  next: Obligation | undefined
}

function summarize(company: Company, obligations: Obligation[]): Summary {
  const open = obligations
    .filter((o) => o.status !== 'DONE' && o.dueDate)
    .sort((a, b) => a.dueDate!.localeCompare(b.dueDate!))
  return {
    company,
    overdue: open.filter((o) => o.status === 'OVERDUE' || daysUntil(o.dueDate!) < 0).length,
    soon: open.filter((o) => daysUntil(o.dueDate!) >= 0 && daysUntil(o.dueDate!) <= 30).length,
    gaps: obligations.filter((o) => o.status === 'NOT_COVERED').length,
    next: open.find((o) => daysUntil(o.dueDate!) >= 0),
  }
}

export function ClientsPage() {
  const { companies, portfolio, openCompany } = useApp()
  const navigate = useNavigate()
  const summaries = companies.map((c) => summarize(c, portfolio[c.id] ?? []))
  const needAttention = summaries.filter((s) => s.overdue > 0 || s.gaps > 0).length
  const sectors = new Set(companies.map((c) => c.profile.sectorPack)).size

  const open = (id: string) => {
    openCompany(id)
    navigate('/')
  }

  return (
    <div className="page">
      <header className="hero">
        <p className="hero__hello">Clientes · {companies.length} empresas de {sectors} sectores distintos.</p>
        <h1 className="hero__title">
          {needAttention === 0 ? 'Todos los clientes están al día.' : needAttention === 1 ? 'Un cliente necesita atención.' : `${needAttention} clientes necesitan atención.`}
        </h1>
      </header>

      <ul className="portfolio">
        {summaries.map((s) => (
          <li key={s.company.id}>
            <button className="portfolio__row" onClick={() => open(s.company.id)}>
              <span className="portfolio__who">
                <span className="portfolio__name">{s.company.legalName}</span>
                <span className="portfolio__sector">{sectorLabel(s.company.profile.sectorPack)}</span>
              </span>
              <span className="portfolio__next">
                {s.next?.dueDate && <DateLeaf iso={s.next.dueDate} />}
                <span>{s.next ? s.next.title : 'Sin plazos próximos'}</span>
              </span>
              <span className="portfolio__count"><strong>{s.soon}</strong> en 30 días</span>
              <span className="portfolio__state">
                {s.overdue > 0 && <span className="pill pill--gap">{s.overdue === 1 ? '1 vencido' : `${s.overdue} vencidos`}</span>}
                {s.gaps > 0 && <span className="pill pill--progress">Municipio sin cubrir</span>}
                {s.overdue === 0 && s.gaps === 0 && <span className="pill pill--ok">Al día</span>}
              </span>
            </button>
          </li>
        ))}
      </ul>
    </div>
  )
}
