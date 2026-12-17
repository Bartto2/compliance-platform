-- company_db · modelo M3 (híbrido relacional + JSONB)
-- Base para services/company-service/src/main/resources/db/migration/V1__init.sql

-- Cliente de la plataforma: una empresa suelta o una gestoría o colegio que agrupa empresas.
create table tenant (
    id          uuid primary key,                     -- igual que el claim tenant_id de Keycloak
    name        text not null,
    plan        text not null default 'FREE',
    created_at  timestamptz not null default now()
);

-- Perfil de la empresa. Columnas fijas para lo común a todos los sectores
-- y attributes JSONB para lo específico de cada sector (lo valida el sector pack).
create table company (
    id                uuid primary key,
    tenant_id         uuid not null,                  -- sin FK: el tenant puede gestionarse en Keycloak
    tax_id            text not null,                  -- NIF/CIF
    legal_name        text not null,
    legal_form        text not null check (legal_form in ('AUTONOMO','SL','SA','COOPERATIVA','CB','OTRA')),
    sector_pack       text not null,                  -- 'SANIDAD-CLINICAS'
    cnae              text,
    region_code       text not null,                  -- 'ES-AN'
    municipality_code text not null,                  -- código INE
    employees         int  not null default 0 check (employees >= 0),
    attributes        jsonb not null default '{}',    -- {"tiene_radiologia":true,"genera_residuos_sanitarios":true}
    created_at        timestamptz not null default now(),
    updated_at        timestamptz not null default now(),
    unique (tenant_id, tax_id)
);
create index company_tenant_idx on company (tenant_id);
create index company_attributes_idx on company using gin (attributes jsonb_path_ops);
