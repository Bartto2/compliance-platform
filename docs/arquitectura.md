# Arquitectura

## Principios
1. **Hexagonal en cada servicio.** El dominio no conoce Spring, JPA ni HTTP, y cambiar un adaptador (REST por eventos, Postgres por otra cosa) no toca el dominio.
2. **Microservicios por contexto de negocio**, no por capa técnica. Cada uno tiene su base de datos.
3. **El sector es un dato, no código.** Un sector nuevo es un *sector pack* (YAML con reglas, atributos y plantillas). Solo se escribe código cuando el sector necesita una estrategia nueva (otro tipo de periodicidad u otro adaptador de tramitación), y entonces se añade como implementación de un puerto existente.
4. **Multi-tenant desde el día 1.** `tenant_id` sale del JWT de Keycloak y está en todas las tablas de negocio.
5. **Personalizar sin forks.** Cada tenant puede desactivar reglas o añadir las suyas (reglas con `tenant_id`), y se le aplican por encima del pack del sector.

## Vista de contenedores

```mermaid
flowchart LR
    U[Cliente web / móvil] -->|OIDC| KC[Keycloak<br/>realm compliance]
    U -->|JWT| GW[gateway]
    GW --> CO[company-service]
    GW --> CP[compliance-service]
    GW -. fase 2 .-> DO[document-service]
    CP -->|puerto CompanyDirectory<br/>REST + token relay| CO
    CO --- DB1[(company_db)]
    CP --- DB2[(compliance_db)]
    DO -.- DB3[(document_db)]
    SP[[sector-packs/*.yaml]] -->|carga al arrancar<br/>o por API admin| CP
    CP -. fase 2 .-> RPA[assist-service<br/>Python + Playwright]
```

## Responsabilidades

| Servicio | Contexto | Datos que posee | API principal |
|---|---|---|---|
| gateway | Entrada, rutas, CORS, token relay | — | `/api/**` |
| company-service | Tenants, empresas, perfil y atributos del sector | `tenant`, `company` | `POST/GET /companies`, `PUT /companies/{id}/profile` |
| compliance-service | Reglas versionadas, sector packs, evaluación, calendario, instancias de obligación | `sector_pack`, `rule`, `rule_version`, `tenant_rule_override`, `obligation_instance`, `holiday` | `GET /companies/{id}/obligations`, `GET /calendar`, `POST /admin/sector-packs` |
| document-service (fase 2) | Certificados, documentos, caducidades | `document`, `document_type` | `POST /documents`, `GET /expirations` |

## Hexágono de compliance-service

```mermaid
flowchart TB
    subgraph in[Adaptadores de entrada]
        R1[ObligationController]
        R2[SectorPackAdminController]
        S1[DailyRecalculationJob]
    end
    subgraph core[Dominio + aplicación]
        P1([EvaluateObligationsUseCase])
        P2([ImportSectorPackUseCase])
        D1[RuleEvaluator<br/>condiciones JSON]
        D2[Periodicity<br/>enum con lambdas]
        D3[WorkingDayCalendar]
        P3([RuleRepository])
        P4([CompanyDirectory])
        P5([ObligationRepository])
        P6([NotificationPort])
    end
    subgraph out[Adaptadores de salida]
        A1[JPA + Postgres]
        A2[RestClient -> company-service]
        A3[Email / log]
    end
    R1 --> P1
    R2 --> P2
    S1 --> P1
    P1 --> D1 & D2 & D3
    P1 --> P3 & P4 & P5 & P6
    P3 & P5 --> A1
    P4 --> A2
    P6 --> A3
```

## Flujo: obligaciones de una empresa
1. `GET /companies/{id}/obligations?from=&to=` → gateway → compliance-service.
2. El caso de uso pide el perfil por `CompanyDirectory`: municipio, forma jurídica, empleados y `attributes`.
3. `RuleRepository` devuelve las versiones vigentes en la fecha de los packs activos (`COMMON-ES` + sector), más los overrides del tenant.
4. `RuleEvaluator` filtra por la condición JSON. `Periodicity` calcula las fechas y `WorkingDayCalendar` mueve los vencimientos a días hábiles.
5. Si una regla es municipal y el municipio no está cubierto, se devuelve `NOT_COVERED` en vez de nada.

## Cómo añadir un sector o un cliente nuevo
- **Sector nuevo:** crear `sector-packs/<sector>.yaml` (atributos, reglas y plantillas) e importarlo. Sin código.
- **Periodicidad o tipo de regla nuevos:** añadir un valor al enum `Periodicity` (una lambda) o una implementación del puerto. Un test y listo.
- **Cliente con reglas propias:** filas en `tenant_rule_override` (desactivar o ajustar) o reglas con `tenant_id`.
- **Municipio nuevo:** reglas con `scope: MUNICIPAL` y `municipality` en la condición. La cobertura se calcula sola.

## Muchos clientes, un solo código
Ver `docs/adr/0002-multi-cliente-un-solo-codigo.md`. Cada cliente es un tenant con su configuración (plan, packs, overrides, flags y branding), no una rama ni un repositorio. Un futuro `tenant-service` hará de backoffice para gestionar todos los clientes.

## Qué no hacemos todavía (y dónde enchufarlo)
| Necesidad futura | Puerto ya previsto | Adaptador futuro |
|---|---|---|
| Eventos entre servicios | `CompanyDirectory`, `NotificationPort` | Kafka o RabbitMQ |
| Flujos largos con pasos humanos | `ProcedureWorkflow` (fase 2) | Flowable embebido |
| Tramitación en sedes | `AssistedFilingPort` (fase 2) | assist-service (Python + Playwright) |
| Firma | `SignaturePort` (fase 2) | EU DSS y firma en el móvil del cliente |
