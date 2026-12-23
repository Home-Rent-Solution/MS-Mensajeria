# MS-Mensajería

[![CI](https://github.com/Home-Rent-Solution/MS-Mensajeria/actions/workflows/ci.yml/badge.svg)](https://github.com/Home-Rent-Solution/MS-Mensajeria/actions/workflows/ci.yml)

Microservicio de **mensajes** de [Home Rent Solution](https://github.com/Home-Rent-Solution). Tiene dos partes:

- **Avisos para el inquilino:** cuando se confirma una reserva, MS-Reservas deja aquí el aviso. El inquilino lo ve en **Mis mensajes** del [frontend](https://github.com/HomeRentSolutionII/homerentsolution-web).
- **Formulario de contacto:** cualquier visitante escribe desde la página Contacto y el administrador lee los mensajes en **Panel → Mensajes**.

## Reglas de negocio

- **Cada inquilino ve solo sus avisos.** `GET /mis-mensajes` toma el correo de la sesión (cabecera `X-Usuario-Correo` que agrega el API Gateway), busca su id en MS-Inquilinos y devuelve los avisos de los que es receptor, del más nuevo al más antiguo. Si no es inquilino, responde 403.
- En los avisos de reserva, el **emisor es el número de reserva** y el **receptor es el id del inquilino**. Por eso un emisor puede tener el mismo número que el receptor (la reserva 1 del inquilino 1), y el servicio lo permite.
- El contenido de un aviso tiene entre 3 y 100 caracteres.
- **Formulario de contacto:** nombre solo con letras (3 a 100), correo válido, teléfono opcional (8 a 11 dígitos), motivo (`consulta`, `publicar`, `reserva`, `sugerencia` u `otro`) y mensaje de 10 a 500 caracteres.

## Endpoints

A través del API Gateway (`http://localhost:8090`).

**Avisos** (`/api/v1/mensajes`):

| Método | Ruta | Quién puede | Qué hace |
|---|---|---|---|
| GET | `/mis-mensajes` | Inquilino | Sus avisos, del más nuevo al más antiguo |
| GET | `/` | Administrador | Todos los avisos |
| GET | `/{id}` | Administrador | Un aviso por su id |
| GET | `/emisor/{id}` y `/receptor/{id}` | Administrador | Avisos de un emisor o de un receptor |
| GET | `/conversacion?emisor=&receptor=` | Administrador | Avisos entre dos ids |
| POST | `/` | Administrador y MS-Reservas | Crea un aviso |
| PUT | `/{id}` | Administrador | Edita un aviso |
| DELETE | `/{id}` | Administrador | Elimina un aviso |

**Contacto** (`/api/v1/contacto`):

| Método | Ruta | Quién puede | Qué hace |
|---|---|---|---|
| POST | `/` | Cualquiera | Envía un mensaje desde el formulario |
| GET | `/` | Administrador | Mensajes recibidos, los más recientes primero |
| DELETE | `/{id}` | Administrador | Elimina un mensaje |

Ejemplo de `GET /mis-mensajes`:

```json
[{ "idMensaje": 3, "contenido": "Tu reserva N° 6 está confirmada: del 10-01-2027 al 12-01-2027. ¡Te esperamos!", "idEmisor": 6, "idReceptor": 1, "fecha": "2026-12-22T20:35:29" }]
```

## Modelo de datos

Base `db_mensajeria`:

| Tabla | Columnas | Notas |
|---|---|---|
| `mensajeria` | `id_mensaje`, `fecha`, `contenido`, `id_emisor`, `id_receptor` | Avisos |
| `mensajes_contacto` | `id_contacto`, `nombre`, `correo`, `telefono`, `motivo`, `mensaje`, `fecha` | Formulario de contacto |

## Comunicación con otros servicios (OpenFeign)

| Servicio | Para qué |
|---|---|
| MS-Inquilinos (:8083) | Saber qué inquilino tiene la sesión (Mis mensajes) |

A MS-Mensajería lo llama MS-Reservas, para dejar el aviso de cada reserva confirmada.

## Cómo levantarlo

Requisitos: **Java 25** y **MySQL** (usuario `root` sin contraseña, o la URL en `SPRING_DATASOURCE_URL`).

```powershell
.\mvnw.cmd spring-boot:run
```

- Puerto: **8087**.
- Crea la base `db_mensajeria` si no existe y la primera vez carga 2 avisos de ejemplo; uno es para el inquilino `inquilino@duoc.cl`.
- Swagger: el de todos los servicios en http://localhost:8090/swagger-ui.html.
- Para el sistema completo, ver el repo [Infraestructura](https://github.com/Home-Rent-Solution/Infraestructura).

## Pruebas

```powershell
.\mvnw.cmd verify
```

32 pruebas con JUnit 5, Mockito y MockMvc, sobre H2 en memoria. `verify` además exige **80 % de cobertura de líneas** con JaCoCo. Se ejecutan solas en cada push con GitHub Actions.

## Tecnologías

Java 25 · Spring Boot 3.4.5 · Spring Data JPA · MySQL 8 · OpenFeign · Eureka Client · springdoc-openapi (Swagger) · Lombok · JUnit 5 · Mockito · H2 · JaCoCo