// Datos de ejemplo para trabajar el frontend sin backend (VITE_USE_MOCKS=true).
// Las fechas son las que calcula el motor real para estos perfiles a 17/12/2026,
// con los plazos que caen en sábado, domingo o festivo ya trasladados al siguiente día hábil.
import type { Company, Obligation, ObligationStatus, Periodicity, Scope, SectorAttribute } from './types'

export const DEMO_TODAY = '2026-12-17'

const CLINIC_ID = '7c1e2d3f-4a5b-4c6d-8e9f-0a1b2c3d4e5f'
const BAR_ID = '9a8b7c6d-5e4f-4a3b-8c2d-1e0f9a8b7c6d'

export const companies: Company[] = [
  {
    id: CLINIC_ID,
    taxId: '12345678Z',
    legalName: 'Clínica Podológica Demo',
    profile: {
      legalForm: 'AUTONOMO', sectorPack: 'SANIDAD-CLINICAS', cnae: '8690', regionCode: 'ES-AN',
      municipalityCode: '14021', employees: 2,
      attributes: { iva_exento: true, tiene_radiologia: true, genera_residuos_sanitarios: true, local_alquilado: true, profesionales_sanitarios: 2 },
    },
  },
  {
    id: BAR_ID,
    taxId: 'B41000000',
    legalName: 'Taberna El Patio SL',
    profile: {
      legalForm: 'SL', sectorPack: 'HOSTELERIA', cnae: '5630', regionCode: 'ES-AN',
      municipalityCode: '41091', employees: 4,
      attributes: { tiene_terraza: true, pone_musica: true, local_alquilado: true },
    },
  },
]

export const sectorAttributes: Record<string, SectorAttribute[]> = {
  'SANIDAD-CLINICAS': [
    { key: 'tiene_radiologia', type: 'boolean', label: 'Tengo equipo de rayos X' },
    { key: 'genera_residuos_sanitarios', type: 'boolean', label: 'Genero residuos sanitarios (agujas, material biológico)' },
    { key: 'profesionales_sanitarios', type: 'integer', label: 'Profesionales sanitarios en la clínica' },
    { key: 'iva_exento', type: 'boolean', label: 'Mi actividad está exenta de IVA' },
    { key: 'local_alquilado', type: 'boolean', label: 'Mi local es alquilado' },
  ],
  HOSTELERIA: [
    { key: 'tiene_terraza', type: 'boolean', label: 'Tengo terraza en la vía pública' },
    { key: 'pone_musica', type: 'boolean', label: 'Pongo música ambiente' },
    { key: 'local_alquilado', type: 'boolean', label: 'Mi local es alquilado' },
  ],
}

type Row = [code: string, title: string, authority: string, scope: Scope, periodicity: Periodicity,
  periodKey: string, due: string | null, status?: ObligationStatus, doneOn?: string]

const AEAT = (code: string, title: string, periodKey: string, due: string, status?: ObligationStatus, doneOn?: string): Row =>
  [code, title, 'AEAT', 'STATE', code === 'AEAT_190' || code === 'AEAT_180' ? 'YEARLY' : 'QUARTERLY', periodKey, due, status, doneOn]

const TGSS = (periodKey: string, due: string, status?: ObligationStatus, doneOn?: string): Row =>
  ['TGSS_SEGUROS_SOCIALES', 'Cotizaciones a la Seguridad Social de la plantilla', 'TGSS', 'STATE', 'MONTHLY', periodKey, due, status, doneOn]

const ONGOING = (code: string, title: string, authority: string, scope: Scope): Row =>
  [code, title, authority, scope, 'CONTINUOUS', 'ONGOING', null]

const clinicRows: Row[] = [
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2026-Q3', '2026-10-20', 'DONE', '2026-10-14'),
  AEAT('AEAT_115', 'Retenciones del alquiler del local (modelo 115)', '2026-Q3', '2026-10-20', 'DONE', '2026-10-14'),
  AEAT('AEAT_130', 'Pago fraccionado de IRPF (modelo 130)', '2026-Q3', '2026-10-20', 'DONE', '2026-10-16'),
  TGSS('2026-10', '2026-11-30', 'DONE', '2026-11-27'),
  TGSS('2026-11', '2026-12-31', 'IN_PROGRESS'),
  ['SAN_SEGURO_RC', 'Seguro de responsabilidad civil profesional', 'COLEGIO_PROFESIONAL', 'SECTOR', 'ON_EXPIRY', 'POLIZA', '2027-01-11'],
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2026-Q4', '2027-01-20'),
  AEAT('AEAT_115', 'Retenciones del alquiler del local (modelo 115)', '2026-Q4', '2027-01-20'),
  AEAT('AEAT_130', 'Pago fraccionado de IRPF (modelo 130)', '2026-Q4', '2027-02-01'),
  AEAT('AEAT_180', 'Resumen anual de retenciones del alquiler (modelo 180)', '2026', '2027-02-01'),
  AEAT('AEAT_190', 'Resumen anual de retenciones (modelo 190)', '2026', '2027-02-01'),
  TGSS('2026-12', '2027-02-01'),
  ['CERT_DIGITAL_RENOVACION', 'Renovación del certificado digital', 'FNMT', 'INTERNAL', 'ON_EXPIRY', 'CERTIFICADO', '2027-02-15'],
  TGSS('2027-01', '2027-03-01'),
  TGSS('2027-02', '2027-03-31'),
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2027-Q1', '2027-04-20'),
  AEAT('AEAT_115', 'Retenciones del alquiler del local (modelo 115)', '2027-Q1', '2027-04-20'),
  AEAT('AEAT_130', 'Pago fraccionado de IRPF (modelo 130)', '2027-Q1', '2027-04-20'),
  TGSS('2027-03', '2027-04-30'),
  TGSS('2027-04', '2027-05-31'),
  TGSS('2027-05', '2027-06-30'),
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2027-Q2', '2027-07-20'),
  AEAT('AEAT_115', 'Retenciones del alquiler del local (modelo 115)', '2027-Q2', '2027-07-20'),
  AEAT('AEAT_130', 'Pago fraccionado de IRPF (modelo 130)', '2027-Q2', '2027-07-20'),
  TGSS('2027-06', '2027-08-02'),
  TGSS('2027-07', '2027-08-31'),
  TGSS('2027-08', '2027-09-30'),
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2027-Q3', '2027-10-20'),
  AEAT('AEAT_115', 'Retenciones del alquiler del local (modelo 115)', '2027-Q3', '2027-10-20'),
  AEAT('AEAT_130', 'Pago fraccionado de IRPF (modelo 130)', '2027-Q3', '2027-10-20'),
  TGSS('2027-09', '2027-11-02'),
  TGSS('2027-10', '2027-11-30'),
  ['SAN_AUTORIZACION_FUNCIONAMIENTO', 'Renovación de la autorización sanitaria de funcionamiento', 'CONSEJERIA_SANIDAD', 'REGIONAL', 'ON_EXPIRY', 'AUTORIZACION', '2029-03-01'],
  ['SAN_RX_CONTROL_CALIDAD', 'Control de calidad periódico del equipo de rayos X', 'CSN', 'STATE', 'ON_EXPIRY', 'EQUIPO_RX', null],
  ONGOING('LAB_REGISTRO_JORNADA', 'Registro diario de jornada de la plantilla', 'INSPECCION_TRABAJO', 'STATE'),
  ONGOING('PRL_EVALUACION_RIESGOS', 'Evaluación de riesgos laborales y plan de prevención', 'INSPECCION_TRABAJO', 'STATE'),
  ONGOING('RGPD_REGISTRO_ACTIVIDADES', 'Registro de actividades de tratamiento de datos', 'AEPD', 'STATE'),
  ONGOING('SAN_RGPD_DATOS_SALUD', 'Evaluación de impacto y medidas reforzadas para datos de salud', 'AEPD', 'STATE'),
  ONGOING('SAN_HISTORIAS_CLINICAS', 'Custodia de historias clínicas (mínimo 5 años desde el alta)', 'CONSEJERIA_SANIDAD', 'STATE'),
  ONGOING('SAN_RESIDUOS_SANITARIOS', 'Contrato con gestor autorizado y documentos de control de residuos sanitarios', 'CONSEJERIA_MEDIO_AMBIENTE', 'REGIONAL'),
  ONGOING('SAN_COLEGIACION', 'Colegiación en vigor de los profesionales sanitarios', 'COLEGIO_PROFESIONAL', 'SECTOR'),
  ONGOING('CONSUMO_HOJAS_RECLAMACIONES', 'Hojas de reclamaciones y cartel informativo a la vista', 'CONSUMO', 'REGIONAL'),
]

const barRows: Row[] = [
  TGSS('2026-10', '2026-11-30', 'OVERDUE'),
  TGSS('2026-11', '2026-12-31'),
  ['AEAT_303', 'IVA trimestral (modelo 303)', 'AEAT', 'STATE', 'QUARTERLY', '2026-Q4', '2027-02-01'],
  ['AEAT_390', 'Resumen anual de IVA (modelo 390)', 'AEAT', 'STATE', 'YEARLY', '2026', '2027-02-01'],
  AEAT('AEAT_111', 'Retenciones de trabajadores y profesionales (modelo 111)', '2026-Q4', '2027-01-20'),
  ['AEAT_200', 'Impuesto sobre Sociedades (modelo 200)', 'AEAT', 'STATE', 'YEARLY', '2026', '2027-07-26'],
  ['RM_DEPOSITO_CUENTAS', 'Depósito de las cuentas anuales', 'REGISTRO_MERCANTIL', 'STATE', 'YEARLY', '2026', '2027-07-30'],
  ['HOSTELERIA_MUNICIPAL_GAP', 'Licencias y tasas municipales sin cubrir en el municipio 41091', 'AYUNTAMIENTO', 'MUNICIPAL', 'CONTINUOUS', 'ONGOING', null, 'NOT_COVERED'],
  ONGOING('HOS_APPCC', 'Plan APPCC y registros diarios de higiene', 'CONSEJERIA_SANIDAD', 'SECTOR'),
  ONGOING('HOS_ALERGENOS', 'Información de alérgenos en carta', 'CONSEJERIA_SANIDAD', 'SECTOR'),
  ONGOING('HOS_MUSICA_LICENCIA', 'Licencia de comunicación pública de música', 'ENTIDADES_GESTION', 'SECTOR'),
  ONGOING('LAB_REGISTRO_JORNADA', 'Registro diario de jornada de la plantilla', 'INSPECCION_TRABAJO', 'STATE'),
]

function toObligation(companyId: string, row: Row): Obligation {
  const [ruleCode, title, authority, scope, periodicity, periodKey, dueDate, status, doneOn] = row
  return {
    companyId, ruleCode, title, authority, scope, periodicity, periodKey, dueDate, doneOn,
    windowFrom: null,
    status: status ?? 'PENDING',
    legalRef: null,
  }
}

export const obligationsByCompany: Record<string, Obligation[]> = {
  [CLINIC_ID]: clinicRows.map((row) => toObligation(CLINIC_ID, row)),
  [BAR_ID]: barRows.map((row) => toObligation(BAR_ID, row)),
}
