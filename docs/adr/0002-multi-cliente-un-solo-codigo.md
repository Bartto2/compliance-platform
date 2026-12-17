# ADR 0002 · Muchos clientes y sectores: un solo código, configuración por tenant

**Estado:** aceptado (17/12/2026)

## Contexto
La plataforma va a tener muchos clientes de sectores distintos, y nosotros necesitamos un panel para gestionarlos a todos. Se planteó dar a cada cliente su propia rama o repositorio.

## Decisión
**No habrá una rama ni un repositorio por cliente.** Hay un solo código y un solo despliegue multi-tenant, y lo que cambia entre clientes es **configuración y datos**:

| Lo que varía por cliente | Dónde vive | ¿Código nuevo? |
|---|---|---|
| Sector y sus obligaciones | sector pack (YAML) | No |
| Reglas propias o desactivadas | `tenant_rule_override` y reglas con `tenant_id` | No |
| Módulos contratados (plan) | `tenant.plan` + feature flags por tenant | No |
| Marca (logo, colores, dominio) | `tenant.branding` (JSONB) | No |
| Lógica realmente distinta | Un puerto nuevo con su adaptador (estrategia), activable por tenant | Sí, pero en el mismo repo y desactivado por defecto |
| Cliente grande que exige instancia propia | El mismo artefacto con otros valores de despliegue | No |

## Por qué no ramas o repositorios por cliente
- Cada arreglo de seguridad o cambio normativo (por ejemplo, Verifactu) habría que aplicarlo N veces, y cada copia acabaría siendo un producto distinto.
- N despliegues, N bases de datos que migrar y N versiones que soportar no los sostiene un equipo de 3 personas.
- Nuestro valor diferencial es el grafo de reglas compartido: una regla que se corrige para un cliente beneficia a todos los del sector.

## Separación que sí tiene sentido
- **Repositorio de código** (este): plataforma y packs base.
- **Repositorio de contenido normativo** (más adelante): los `sector-packs/` cuando los mantengan personas no técnicas (gestor o abogado), con revisión por PR. Se importa por API, sin desplegar.
- **Repositorio de despliegue** (más adelante): valores por entorno o por cliente dedicado (Helm o compose), sin código.

## Consecuencias
- Nuevo servicio **tenant-service** (backoffice): alta y baja de tenants, plan, packs activos, flags, branding y un panel para `platform-admin`. Crea en Keycloak el grupo con su `tenant_id`.
- El usuario final es una empresa: entra con su login y solo ve la suya, sin selector. La vista de muchas empresas es de la administración de Aldía (`platform-admin`) y, más adelante, del profesional asociado (`partner-professional`) para los clientes que atienda.
- Las gestorías y colegios son un canal de venta (pueden revender con su marca), no un tipo de usuario final con selector.
- Hay que aislar los datos con Row Level Security por `tenant_id` antes de tener clientes reales.
