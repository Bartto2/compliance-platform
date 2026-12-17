// Cliente HTTP de la API. Con VITE_USE_MOCKS=true devuelve los datos de ejemplo y no llama al backend.
import { getToken } from '../auth/keycloak'
import * as mocks from './mocks'
import type { Company, CompanyProfile, Obligation, SectorAttribute } from './types'

export const USE_MOCKS = import.meta.env.VITE_USE_MOCKS !== 'false'

async function request<T>(path: string, init: RequestInit = {}): Promise<T> {
  const token = await getToken()
  const response = await fetch(`/api${path}`, {
    ...init,
    headers: { 'Content-Type': 'application/json', Authorization: `Bearer ${token}`, ...init.headers },
  })
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}))
    throw new Error(problem.detail ?? `Error ${response.status} al llamar a ${path}`)
  }
  return response.json() as Promise<T>
}

/** Empresas visibles para el usuario: la suya si es cliente; todas si es del equipo de la plataforma. */
export async function listCompanies(asPlatformAdmin: boolean, demoCompanyId?: string): Promise<Company[]> {
  if (USE_MOCKS) return asPlatformAdmin ? mocks.companies : mocks.companies.filter((c) => c.id === demoCompanyId)
  return request<Company[]>(asPlatformAdmin ? '/admin/companies' : '/companies')
}

export async function listObligations(companyId: string): Promise<Obligation[]> {
  if (USE_MOCKS) return mocks.obligationsByCompany[companyId] ?? []
  return request<Obligation[]>(`/companies/${companyId}/obligations`)
}

export async function updateProfile(companyId: string, profile: CompanyProfile): Promise<Company> {
  if (USE_MOCKS) {
    const company = mocks.companies.find((c) => c.id === companyId)!
    company.profile = profile
    return company
  }
  return request<Company>(`/companies/${companyId}/profile`, { method: 'PUT', body: JSON.stringify(profile) })
}

/** Pendiente en el backend: endpoint con el esquema de atributos del sector pack. */
export async function sectorAttributes(sectorPack: string): Promise<SectorAttribute[]> {
  return mocks.sectorAttributes[sectorPack] ?? []
}
