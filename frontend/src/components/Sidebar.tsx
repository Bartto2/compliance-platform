// Navegación lateral según el rol.
// Cliente: su empresa (sin selector) y sus secciones. Administración: clientes y sectores, y el panel
// del cliente que tenga abierto.
import { NavLink, useNavigate } from 'react-router-dom'
import { useApp } from '../state/AppContext'

const CLIENT_LINKS = [
  { to: '/', label: 'Panel' },
  { to: '/calendario', label: 'Calendario' },
  { to: '/obligaciones', label: 'Obligaciones' },
  { to: '/documentos', label: 'Documentos y caducidades' },
  { to: '/empresa', label: 'Datos de la empresa' },
]

const ADMIN_LINKS = [
  { to: '/admin', label: 'Clientes' },
  { to: '/admin/sectores', label: 'Sectores' },
]

const ROLE_LABEL: Record<string, string> = {
  'platform-admin': 'Administración de Aldía',
  'tenant-admin': 'Administradora de la empresa',
  'tenant-user': 'Usuario (solo consulta)',
  'partner-professional': 'Profesional asociado',
}

function Links({ links }: { links: { to: string; label: string }[] }) {
  return (
    <nav className="nav">
      {links.map((link) => (
        <NavLink key={link.to} to={link.to} end className={({ isActive }) => `nav__link ${isActive ? 'is-active' : ''}`}>
          {link.label}
        </NavLink>
      ))}
    </nav>
  )
}

export function Sidebar() {
  const { user, isAdmin, company, openCompany, signOut } = useApp()
  const navigate = useNavigate()

  const closeClient = () => {
    openCompany(null)
    navigate('/admin')
  }

  return (
    <aside className="sidebar">
      <div className="brand">
        <img src="/favicon.svg" alt="" width={26} height={26} />
        <span>Aldía</span>
      </div>

      {isAdmin && (
        <div className="nav-group">
          <p className="nav-group__label">Administración</p>
          <Links links={ADMIN_LINKS} />
        </div>
      )}

      {company && (
        <div className="nav-group">
          <p className="nav-group__label">{isAdmin ? 'Cliente abierto' : 'Tu empresa'}</p>
          <p className="company-name">{company.legalName}</p>
          <Links links={CLIENT_LINKS} />
          {isAdmin && <button className="link-button" onClick={closeClient}>Cerrar este cliente</button>}
        </div>
      )}

      <div className="sidebar__user">
        <p className="sidebar__name">{user?.name}</p>
        <p className="sidebar__email">{user?.roles.map((r) => ROLE_LABEL[r] ?? r).join(', ')}</p>
        <button className="link-button" onClick={signOut}>Cerrar sesión</button>
      </div>
    </aside>
  )
}
