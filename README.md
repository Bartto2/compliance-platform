# Aldía · compliance-platform

Motor de obligaciones para pymes y autónomos en España. A partir del perfil de una empresa calcula qué tiene que presentar, cuándo vence y qué documentos caducan, sin necesidad de gestoría para saberlo. Es una plataforma horizontal que se especializa por sector con **sector packs** (YAML). El primer sector son las clínicas sanitarias pequeñas.

- Por qué esta idea y este stack: [`docs/decisiones/consejo-ideas.md`](docs/decisiones/consejo-ideas.md)
- Arquitectura (hexagonal + microservicios): [`docs/arquitectura.md`](docs/arquitectura.md)
- Base de datos: 4 modelos probados y el motivo de la elección en [`docs/base-de-datos/modelos.md`](docs/base-de-datos/modelos.md)
- Guía para quien desarrolle (personas o Claude Code): [`CLAUDE.md`](CLAUDE.md)

## Estructura
```
libs/platform-common         shared kernel (TenantId, errores ProblemDetail)
libs/platform-security       Spring Security + Keycloak (JWT → roles y tenant), autoconfigurado
services/gateway             Spring Cloud Gateway MVC: entrada única, CORS, rutas
services/company-service     empresas y su perfil (JPA, JSONB)
services/compliance-service  motor: reglas versionadas, evaluación, calendario (JDBC, daterange, JSONB)
sector-packs/                COMMON-ES, SANIDAD-CLINICAS, HOSTELERIA
frontend/                    React + Vite + TypeScript (funciona con datos de ejemplo sin backend)
infra/                       docker-compose (Postgres + Keycloak), realm, init de bases de datos
```

## Arrancar en local
Necesitas Java 21, Maven, Docker y Node 22.

```bash
# 1. Infraestructura
docker compose -f infra/docker-compose.yml up -d

# 2. Backend (cada servicio en una terminal)
mvn -q install -DskipTests
mvn -pl services/company-service spring-boot:run -Dspring-boot.run.profiles=demo
mvn -pl services/compliance-service spring-boot:run
mvn -pl services/gateway spring-boot:run

# 3. Frontend
cd frontend && cp .env.example .env && npm install && npm run dev
```

- Frontend: http://localhost:5173. Con `VITE_USE_MOCKS=true` no necesita backend.
- Keycloak: http://localhost:8180 (admin/admin). Usuario de prueba: `demo@clinica.test` / `demo`.
- Swagger de cada servicio: `http://localhost:808{1,2}/swagger-ui.html`

## Añadir un sector
1. Copia `sector-packs/hosteleria.yaml` y cambia el código, los atributos y las reglas.
2. Reinicia compliance-service o haz `POST /api/admin/sector-packs` con el YAML (rol `platform-admin`).
3. En la empresa, pon `sectorPack` con el código nuevo. No hace falta tocar código ni hacer migraciones.
