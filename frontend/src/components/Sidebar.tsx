// Navegación lateral con selector de empresa (un tenant de gestoría puede tener muchas).
import { NavLink } from 'react-router-dom'
import { USE_MOCKS } from '../api/client'
import { logout } from '../auth/keycloak'
import { useApp } from '../state/AppContext'

const LINKS = [
  { to: '/', label: 'Panel' },
  { to: '/calendario', label: 'Calendario' },
  { to: '/obligaciones', label: 'Obligaciones' },
  { to: '/documentos', label: 'Documentos y caducidades' },
  { to: '/empresa', label: 'Datos de la empresa' },
]

export function Sidebar() {
  const { user, companies, company, selectCompany } = useApp()
  return (
    <aside className="sidebar">
      <div className="brand">
        <img src="/favicon.svg" alt="" width={26} height={26} />
        <span>Aldía</span>
      </div>

      <label className="switcher">
        <span className="switcher__label">Empresa</span>
        <select value={company?.id ?? ''} onChange={(e) => selectCompany(e.target.value)}>
          {companies.map((c) => (
            <option key={c.id} value={c.id}>{c.legalName}</option>
          ))}
        </select>
      </label>

      <nav className="nav" aria-label="Secciones">
        {LINKS.map((link) => (
          <NavLink key={link.to} to={link.to} end className={({ isActive }) => `nav__link ${isActive ? 'is-active' : ''}`}>
            {link.label}
          </NavLink>
        ))}
      </nav>

      <div className="sidebar__user">
        <p className="sidebar__name">{user?.name}</p>
        <p className="sidebar__email">{user?.email}</p>
        {!USE_MOCKS && <button className="link-button" onClick={() => logout(USE_MOCKS)}>Cerrar sesión</button>}
        {USE_MOCKS && <p className="sidebar__demo">Datos de ejemplo</p>}
      </div>
    </aside>
  )
}
