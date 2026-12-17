# CLAUDE.md — compliance-platform

Contexto para Claude Code. Léelo entero antes de tocar código.

## Qué es
Plataforma SaaS que quita burocracia a pymes y autónomos en España. El núcleo es un **motor de obligaciones**: a partir del perfil de una empresa (forma jurídica, sector, municipio, empleados y atributos del sector) calcula qué obligaciones tiene, cuándo vencen, qué documentos caducan y qué trámites hay que preparar. Es horizontal y se especializa en cada sector con **sector packs**.

- Primer sector: **clínicas sanitarias pequeñas** (podología, fisioterapia, dental). Hay que validarlo con 10–15 clínicas. Si no funciona, se pasa a hostelería.
- La plataforma **avisa y prepara**, pero **no presenta nada sin la aprobación del cliente**. Los trámites con firma los ejecuta un profesional asociado (gestor, graduado social o técnico). Los envíos se aprueban con un botón y nunca se guarda el `.pfx` del cliente.
- Decisión tomada en un consejo de 7 agentes. Resumen en `docs/decisiones/consejo-ideas.md`.
- **Muchos clientes de muchos sectores con un solo código** (ADR 0002): nada de ramas ni repos por cliente. Lo que cambia por cliente es configuración (sector pack, overrides, plan, flags, branding). Si un cliente necesita lógica distinta: puerto + adaptador activable por tenant, en este mismo repo.

## Stack (decidido, no cambiar sin un ADR)
- Java 21 y Spring Boot 3.5.x + Spring Cloud 2025.0.x (ver `docs/adr/0001-version-spring-boot.md`; migrar a Boot 4 después).
- PostgreSQL 16, con **una base de datos por servicio**. Migraciones con Flyway.
- Keycloak como IdP. Cada servicio es un OAuth2 Resource Server (JWT). El realm `compliance` está en `infra/keycloak/`.
- Spring Cloud Gateway (variante MVC) como puerta de entrada.
- Programador: db-scheduler o Quartz con tabla `obligation_instance`. Nada de Temporal ni Kafka por ahora: hay puertos de salida preparados para cambiarlos después.
- Más adelante: microservicio Python con Playwright, solo para tramitación asistida.

## Arquitectura
Lee `docs/arquitectura.md`. En resumen: hexagonal y microservicios en un monorepo Maven multi-módulo.

```
libs/platform-common        shared kernel: TenantId, errores (ProblemDetail), eventos de dominio
libs/platform-security      autoconfig: Keycloak JWT -> roles + tenant (TenantContext)
services/gateway            enrutado + token relay
services/company-service    tenants, empresas y perfil (attributes JSONB validados por el sector pack)
services/compliance-service catálogo de reglas versionadas, sector packs, evaluación y calendario
services/document-service   (fase 2) certificados, documentos y caducidades
sector-packs/               YAML de reglas por sector (se cargan en compliance-service)
infra/                      docker-compose, realm de Keycloak, init de Postgres
```

Paquetes dentro de cada servicio (`com.compliance.<servicio>`):
```
domain/model          entidades y value objects (records); sin Spring ni JPA
domain/port/in        casos de uso (interfaces)
domain/port/out       repositorios y clientes (interfaces)
application           implementación de los casos de uso (@Service fino, @Transactional)
infrastructure/in/rest      controladores, DTOs y mappers
infrastructure/out/persistence  entidades JPA, repositorios Spring Data y adaptadores
infrastructure/out/client   adaptadores REST hacia otros servicios
infrastructure/config       beans y seguridad
```
Una prueba con **ArchUnit** en cada servicio hace cumplir la regla de dependencias: `domain` no depende de nada; `application` solo depende de `domain`.

## Base de datos (decidida)
Modelo **M3: híbrido relacional + JSONB**. El análisis y el benchmark están en `docs/base-de-datos/`.
- Las reglas tienen versiones con `validity daterange` y `EXCLUDE USING gist` para que no haya solapes.
- `condition` y `schedule` se guardan en JSONB.
- En la empresa, `attributes` va en JSONB con índice GIN. Un atributo de sector nuevo no exige DDL; lo valida el sector pack.
- `tenant_id` en todas las tablas de negocio. Más adelante, Row Level Security.
- compliance-service usa **JdbcClient** (no JPA) por daterange, jsonb y text[]; company-service usa JPA.
- Hay SQL ya probado en `docs/base-de-datos/schema-*.sql`: úsalo como base de `V1__init.sql`.

## Convenciones de código (las pide el dueño)
- Clean code: métodos cortos y sin cadenas de submétodos triviales. Prima la legibilidad.
- Lambdas y streams donde aclaren el código, no por usarlos.
- Comentarios Javadoc en las clases y en los métodos públicos de los puertos y casos de uso, explicando el porqué.
- Records para value objects y DTOs. Sin Lombok en el dominio.
- Cambios mínimos y focalizados: no toques nada fuera del alcance de la tarea y no sobrediseñes.
- Tests: unitarios del dominio con JUnit 5 y AssertJ, e integración con Testcontainers (Postgres).

## Seguridad
- Roles del realm: `platform-admin`, `tenant-admin`, `tenant-user`, `partner-professional`.
- Cada tenant es un **grupo de Keycloak** con el atributo `tenant_id`. El mapper de usuario lo pone en el token y `platform-security` lo expone con `CurrentTenant`.
- El tenant sale siempre del token, nunca de la URL ni del cuerpo.
- Datos de salud (sector clínicas) → RGPD art. 9: cifrado en reposo y sin datos de pacientes en el MVP.

## Estado (17/12/2026)
Escrito sin poder compilar Java (Maven Central bloqueado en el entorno de origen). Sí está verificado:
- El dominio de compliance-service y de company-service compila con `javac` y calcula bien (303 del 4T → 1/2/2027 por caer en sábado; `NOT_COVERED` en municipios sin cubrir).
- Los esquemas SQL y las migraciones V1, V2 y demo se han ejecutado en PostgreSQL 16, incluida la restricción `EXCLUDE` y el upsert de reglas.
- El frontend compila (`npm run build`) y se ha revisado con capturas en escritorio y en móvil.

## Pendiente (en orden)
1. `mvn verify` y corregir lo que falle (es lo primero: nada de Spring se ha compilado aún).
2. Tests de integración con Testcontainers: `JdbcRuleCatalog` (importar packs dos veces sin duplicar) y `CompanyPersistenceAdapter`.
3. `docker compose up` + los 3 servicios + frontend con `VITE_USE_MOCKS=false`, de extremo a extremo con Keycloak.
4. Endpoint `GET /sector-packs/{code}/attributes` (el frontend lo simula en `api/client.ts`) y validar `company.attributes` contra ese esquema.
5. **tenant-service (backoffice)** para `platform-admin`: alta de tenants (empresa, gestoría o colegio y dedicado), plan, packs activos, feature flags y branding en JSONB; crea el grupo en Keycloak. Mueve aquí la tabla `tenant` de company-service. Panel de gestión de todos los clientes en el frontend (ruta `/admin`, solo para el rol `platform-admin`).
6. Row Level Security por `tenant_id` en las bases de datos de negocio.
7. Tabla `obligation_instance`: persistir estados (DONE, IN_PROGRESS) con db-scheduler y un recálculo diario.
8. Atributo `is_cuota_positiva` para el modelo 202 y festivos autonómicos y locales.
9. Fase 2: document-service (fechas de caducidad; hoy el frontend las guarda en memoria), avisos por email y microservicio Python de tramitación asistida.
10. Migrar a Spring Boot 4 (ADR 0001).

## Frontend
- React + Vite + TS en `frontend/`. Sin librerías de componentes: el diseño es propio (ver comentario en `src/index.css`).
- Concepto visual: el registro administrativo. Hojas de taco para las fechas y un sello violeta (filtro SVG) para lo presentado. El violeta es el único acento: no lo uses para decorar.
- Tipografía: Public Sans con cifras tabulares. Jerarquía con filetes, sin tarjetas con sombra.
- Textos en español, en segunda persona y orientados a la acción ("Añadir fechas de caducidad", no "Enviar").

## Cómo arrancar
```
docker compose -f infra/docker-compose.yml up -d   # postgres + keycloak
mvn -q verify
```
Keycloak: http://localhost:8180 (admin/admin). Usuario de prueba: `demo@clinica.test` / `demo`.
