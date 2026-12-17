-- compliance_db · modelo M3 (híbrido relacional + JSONB)
-- Base para services/compliance-service/src/main/resources/db/migration/V1__init.sql
create extension if not exists btree_gist;

-- Un sector pack agrupa las reglas de un sector (COMMON-ES es el pack común a todos).
create table sector_pack (
    code            text primary key,                 -- 'COMMON-ES', 'SANIDAD-CLINICAS'
    name            text        not null,
    pack_version    text        not null,             -- versión semántica del YAML importado
    extends_codes   text[]      not null default '{}', -- packs heredados, p. ej. {COMMON-ES}
    covered_municipalities text[] not null default '{}', -- municipios con reglas locales cargadas (códigos INE)
    attribute_schema jsonb      not null default '{}', -- JSON Schema de company.attributes para este sector
    imported_at     timestamptz not null default now()
);

-- Identidad estable de una obligación. Lo que cambia con el tiempo va en rule_version.
create table rule (
    id          bigserial primary key,
    code        text not null,                        -- 'AEAT_303', 'SAN_AUTORIZACION_RENOVACION'
    pack_code   text not null references sector_pack(code),
    tenant_id   uuid,                                 -- null = regla del pack; no null = regla propia del cliente
    scope       text not null check (scope in ('STATE','REGIONAL','MUNICIPAL','SECTOR','INTERNAL')),
    authority   text not null,                        -- 'AEAT', 'TGSS', 'CONSEJERIA_SANIDAD', 'AYUNTAMIENTO'
    title       text not null,
    unique nulls not distinct (code, tenant_id)
);

-- Versión de la regla: condición y calendario vigentes en un intervalo de fechas.
-- EXCLUDE garantiza en la BD que dos versiones de la misma regla nunca se solapan.
create table rule_version (
    id          bigserial primary key,
    rule_id     bigint    not null references rule(id) on delete cascade,
    validity    daterange not null,
    periodicity text      not null,                   -- MONTHLY, QUARTERLY, YEARLY, ONE_OFF, ON_EXPIRY, CONTINUOUS
    condition   jsonb     not null default '{}',      -- {"all":[{"attr":"employees","op":"gte","value":1}]}
    schedule    jsonb     not null default '{}',      -- {"window":{"fromDay":1,"toDay":20},"months":[1,4,7,10]}
    legal_ref   text,                                 -- enlace al BOE o a la norma
    exclude using gist (rule_id with =, validity with &&)
);
create index rule_version_validity_idx on rule_version using gist (validity);

-- Ajustes por cliente sin duplicar reglas: desactivar o cambiar parámetros.
create table tenant_rule_override (
    tenant_id   uuid   not null,
    rule_id     bigint not null references rule(id) on delete cascade,
    enabled     boolean not null default true,
    params      jsonb   not null default '{}',
    primary key (tenant_id, rule_id)
);

-- Obligación concreta de una empresa en un periodo: es lo que ve el cliente.
create table obligation_instance (
    id          bigserial primary key,
    tenant_id   uuid   not null,
    company_id  uuid   not null,                      -- id en company-service (sin FK: otra BD)
    rule_version_id bigint not null references rule_version(id),
    period_key  text   not null,                      -- '2027-Q1', '2027-03', 'ONCE'
    window_from date,
    due_date    date,
    status      text   not null default 'PENDING'
                check (status in ('PENDING','IN_PROGRESS','DONE','OVERDUE','NOT_COVERED','DISMISSED')),
    updated_at  timestamptz not null default now(),
    unique (company_id, rule_version_id, period_key)
);
create index obligation_due_idx on obligation_instance (tenant_id, status, due_date);

-- Festivos para el cálculo de días hábiles (ámbito nacional, autonómico o local).
create table holiday (
    day         date not null,
    region_code text not null default 'ES',           -- 'ES', 'ES-AN', 'ES-MD', código INE de municipio
    name        text not null,
    primary key (day, region_code)
);
