# OrderFlow API

API REST de gestión de clientes, productos y pedidos con control transaccional de stock, autenticación JWT por roles, migraciones SQL con Flyway y despliegue contenerizado.

## Demo en vivo

- **Swagger UI:** `[https://orderflow-api-ayh7.onrender.com/swagger-ui.html](https://orderflow-api-ayh7.onrender.com/swagger-ui.html)`
- **Credenciales de prueba:**
  - `ADMIN`: `admin@orderflow.com` / `admin123` (puede crear productos, listar clientes y confirmar pedidos)
  - `USER`: `user@orderflow.com` / `user123` (puede consultar catálogo, crear pedidos y cancelar)

> *Nota: Alojado en plan gratuito (Render + Neon). La primera petición tras un periodo de inactividad puede tardar ~45–60 segundos en despertar el contenedor.*

## Stack técnico

- **Backend:** Java 21, Spring Boot 4, Spring Data JPA, Spring Security (JWT stateless)
- **Base de datos:** PostgreSQL 17, Flyway (migraciones versionadas `V1`, `V2`)
- **Testing y documentación:** JUnit 5, Mockito, OpenAPI / Swagger UI
- **Infraestructura:** Docker (multi-stage build y Docker Compose), GitHub Actions (CI), Render y Neon

## Decisiones de diseño destacadas

- **Consistencia de inventario:** la confirmación y cancelación de pedidos se ejecutan bajo `@Transactional` y las entidades `Product` utilizan bloqueo optimista (`@Version`) para prevenir condiciones de carrera en el descuento de stock.
- **Consultas optimizadas:** uso de `@EntityGraph` en repositorios y `open-in-view: false` para evitar el problema N+1 y consultas implícitas fuera de la capa de servicio.
- **Contratos y errores estandarizados:** DTOs inmutables con Java `record`, validaciones con Jakarta Validation y manejo global de excepciones con `ProblemDetail` (RFC 7807).
- **Esquema controlado por migraciones:** `ddl-auto: validate` garantizando que Flyway es la única fuente de verdad del esquema SQL.

## Endpoints principales

| Método | Ruta | Rol requerido | Descripción |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Público | Registro de usuario (`USER`) |
| `POST` | `/api/auth/login` | Público | Login y generación de JWT |
| `GET` / `POST` | `/api/products` | Autenticado / `ADMIN` | Listar catálogo / crear producto |
| `GET` / `POST` | `/api/customers` | `ADMIN` / Autenticado | Listar clientes / crear cliente |
| `GET` / `POST` | `/api/orders` | Autenticado | Consultar / crear pedido (`PENDING`) |
| `POST` | `/api/orders/{id}/confirm` | `ADMIN` | Confirmar pedido y descontar stock |
| `POST` | `/api/orders/{id}/cancel` | Autenticado | Cancelar pedido (restaura stock si estaba confirmado) |

## Ejecución en local

### Con Docker Compose (API + PostgreSQL)
```bash
docker compose up --build
