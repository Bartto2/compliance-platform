# Modelos de datos evaluados

He probado cuatro modelos en PostgreSQL 16 con 3 sectores, 900 reglas (cada una con 2 versiones) y 50.000 empresas. El script está en `bench.py` y los resultados en `results.json`.

## M1 · Relacional normalizado
Cada atributo del sector es una columna y cada condición, una fila.

```mermaid
erDiagram
    SECTOR ||--o{ RULE : agrupa
    RULE ||--o{ RULE_VERSION : versiona
    RULE_VERSION ||--o{ RULE_CONDITION : filtra
    SECTOR ||--o{ COMPANY : clasifica
    COMPANY {
        int id
        bool tiene_radiologia
        bool tiene_terraza
        bool gestiona_residuos
    }
    RULE_CONDITION {
        text attribute
        text operator
        text value
    }
```

## M2 · Relacional con EAV (entidad-atributo-valor)
El perfil de la empresa se guarda como filas `clave/valor`.

```mermaid
erDiagram
    COMPANY ||--o{ COMPANY_ATTRIBUTE : tiene
    RULE ||--o{ RULE_VERSION : versiona
    RULE_VERSION ||--o{ RULE_CONDITION : filtra
    COMPANY_ATTRIBUTE {
        int company_id
        text key
        text value
    }
```

## M3 · Híbrido relacional + JSONB ✅ elegido
Lo estable va en columnas, con claves y restricciones. Lo que cambia según el sector va en JSONB.

```mermaid
erDiagram
    SECTOR_PACK ||--o{ RULE : contiene
    RULE ||--o{ RULE_VERSION : "versiona (sin solapes)"
    RULE ||--o{ TENANT_RULE_OVERRIDE : "ajusta por cliente"
    RULE_VERSION ||--o{ OBLIGATION_INSTANCE : genera
    TENANT ||--o{ COMPANY : agrupa
    RULE_VERSION {
        daterange validity
        text periodicity
        jsonb condition
        jsonb schedule
    }
    COMPANY {
        uuid tenant_id
        text legal_form
        text municipality_code
        int employees
        jsonb attributes
    }
    OBLIGATION_INSTANCE {
        uuid company_id
        text period_key
        date due_date
        text status
    }
```

## M4 · Documental (todo en JSONB)
Un documento por regla, con sus versiones dentro, y otro por empresa.

## Resultados

| Modelo | Tamaño | Q1 reglas vigentes (ms) | Q2 empresas afectadas (ms) | ¿Cambio de esquema por atributo nuevo? | ¿La BD impide versiones solapadas? |
|---|---|---|---|---|---|
| M1 normalizado | 5 MB | 0,48 | 0,61 | **Sí**, ALTER TABLE en cada sector | No |
| M2 EAV | 29 MB | 0,52 | 6,81 | No | No |
| **M3 híbrido** | 15 MB | 2,41 | 5,05 | **No** | **Sí** (EXCLUDE + daterange) |
| M4 documental | 18 MB | 1,71 | 8,07 | No | No: la versión queda oculta dentro del JSON |

Q3 y Q4 no se miden en milisegundos: Q3 es la columna de cambio de esquema y Q4 la de versiones solapadas.

## Por qué M3
- **Escalar a sectores nuevos sin migraciones.** El atributo nuevo (por ejemplo, `tiene_autoclave`) va en `attributes` y lo valida el JSON Schema del sector pack. M1 obliga a hacer un ALTER TABLE por cada sector.
- **Integridad donde importa.** Que dos versiones de una norma se solapen sería un error legal. M3 es el único modelo en el que lo impide la propia base de datos.
- **Rendimiento de sobra.** Todas las consultas tardan unos pocos milisegundos con 50.000 empresas. Q2 se apoya en el índice GIN `jsonb_path_ops`.
- **EAV descartado:** ocupa seis veces más y obliga a hacer JOINs para leer cualquier perfil.
- **Documental descartado:** pierde las claves foráneas y las restricciones, y versionar exige reescribir el documento entero.

## Reglas para futuras migraciones
1. Un atributo que se filtre en el 80 % de las consultas de todos los sectores pasa de JSONB a columna con una migración de Flyway.
2. Nunca se borra una `rule_version`: se cierra su `validity` y se crea otra.
3. Cada servicio tiene su propia base de datos. Entre servicios no hay claves foráneas, solo identificadores.
