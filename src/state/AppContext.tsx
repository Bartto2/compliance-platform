// Estado global mínimo: usuario, empresas del tenant, empresa activa y sus obligaciones.
import { createContext, useContext, useEffect, useState, type ReactNode } from 'react'
import { listCompanies, listObligations, USE_MOCKS } from '../api/client'
import type { Company, Obligation } from '../api/types'
import { login, type SessionUser } from '../auth/keycloak'

interface AppState {
  user: SessionUser | null
  companies: Company[]
  company: Company | null
  obligations: Obligation[]
  loading: boolean
  error: string | null
  selectCompany: (id: string) => void
  refresh: () => void
}

const AppContext = createContext<AppState | null>(null)

export function AppProvider({ children }: { children: ReactNode }) {
  const [user, setUser] = useState<SessionUser | null>(null)
  const [companies, setCompanies] = useState<Company[]>([])
  const [companyId, setCompanyId] = useState<string | null>(null)
  const [obligations, setObligations] = useState<Obligation[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [version, setVersion] = useState(0)

  // Arranque: sesión y empresas del tenant.
  useEffect(() => {
    async function start() {
      try {
        setUser(await login(USE_MOCKS))
        const list = await listCompanies()
        setCompanies(list)
        setCompanyId(list[0]?.id ?? null)
      } catch (e) {
        setError((e as Error).message)
      } finally {
        setLoading(false)
      }
    }
    start()
  }, [])

  // Cada vez que cambia la empresa activa (o se pide refrescar), se recalculan sus obligaciones.
  useEffect(() => {
    if (!companyId) return
    async function load(id: string) {
      try {
        setObligations(await listObligations(id))
        setError(null)
      } catch (e) {
        setError((e as Error).message)
      }
    }
    load(companyId)
  }, [companyId, version])

  const value: AppState = {
    user,
    companies,
    company: companies.find((c) => c.id === companyId) ?? null,
    obligations,
    loading,
    error,
    selectCompany: setCompanyId,
    refresh: () => setVersion((v) => v + 1),
  }
  return <AppContext.Provider value={value}>{children}</AppContext.Provider>
}

export function useApp(): AppState {
  const ctx = useContext(AppContext)
  if (!ctx) throw new Error('useApp debe usarse dentro de <AppProvider>')
  return ctx
}
