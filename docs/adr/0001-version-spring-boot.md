# ADR 0001 · Versión de Spring Boot

**Estado:** aceptado de forma provisional (17/12/2026)

## Contexto
La base se escribió en un entorno sin acceso a Maven Central, así que no se pudo compilar. Había que elegir entre Spring Boot 4.x (la rama actual) y 3.5.x.

## Decisión
Empezar con **Spring Boot 3.5.x y Spring Cloud 2025.0.x**. Son APIs conocidas: menos riesgo de que la primera compilación falle por nombres de starters o paquetes.

## Consecuencias
- Primera tarea en Claude Code: `mvn verify`, corregir lo que falle y subir el parche de 3.5 al último disponible.
- Después, migrar a Boot 4 en una rama propia. Puntos que cambian: starters renombrados (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway`), Jackson 3 (`tools.jackson`) en `JdbcRuleCatalog` y `SectorPackLoader`, y Spring Cloud 2025.1. La arquitectura hexagonal limita el cambio a `infrastructure`.
