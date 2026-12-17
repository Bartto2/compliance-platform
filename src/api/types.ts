// Contratos de la API. Reflejan los records de Java de company-service y compliance-service.

export type Scope = 'STATE' | 'REGIONAL' | 'MUNICIPAL' | 'SECTOR' | 'INTERNAL'
export type Periodicity = 'MONTHLY' | 'QUARTERLY' | 'YEARLY' | 'ONE_OFF' | 'CONTINUOUS' | 'ON_EXPIRY'
export type ObligationStatus = 'PENDING' | 'IN_PROGRESS' | 'DONE' | 'OVERDUE' | 'NOT_COVERED' | 'DISMISSED'

export interface Obligation {
  companyId: string
  ruleCode: string
  title: string
  authority: string
  scope: Scope
  periodicity: Periodicity
  periodKey: string
  windowFrom: string | null
  dueDate: string | null
  status: ObligationStatus
  legalRef: string | null
  /** Fecha en que se presentó (solo en DONE). Llegará de obligation_instance. */
  doneOn?: string
}

export interface CompanyProfile {
  legalForm: 'AUTONOMO' | 'SL' | 'SA' | 'COOPERATIVA' | 'CB' | 'OTRA'
  sectorPack: string
  cnae: string | null
  regionCode: string
  municipalityCode: string
  employees: number
  attributes: Record<string, unknown>
}

export interface Company {
  id: string
  taxId: string
  legalName: string
  profile: CompanyProfile
}

/** Atributo que pide un sector pack (sale del bloque "attributes" del YAML). */
export interface SectorAttribute {
  key: string
  type: 'boolean' | 'integer'
  label: string
}
