# Inventario

API de inventario con Spring Boot y PostgreSQL. Incluye productos, entradas y salidas, y login con roles.

## Ejecutar

Necesitas Java 25 y PostgreSQL.

1. Crea la base de datos: `CREATE DATABASE inventario;`
2. Si tu clave no es `postgres`, crea `application-local.properties` en la carpeta del proyecto con `spring.datasource.password=tu_clave`.
3. En la carpeta del proyecto: `mvnw.cmd spring-boot:run` (Windows) o `./mvnw spring-boot:run` (Mac/Linux).
4. Abre http://localhost:8080/swagger-ui.html

## Ejecutar con Docker

Solo necesitas Docker, ni Java ni PostgreSQL: `docker compose up --build`

Usa su propia base de datos, separada de la de tu PC. Para apagarlo: `docker compose down`.

## Pruebas

`mvnw.cmd test` (Windows) o `./mvnw test` (Mac/Linux). Usan una base en memoria.

## Entrar

La primera vez se crea el usuario `admin` con clave `admin123`. Para usar otra, define la variable `ADMIN_PASSWORD` antes del primer arranque.

1. En Swagger, usa `POST /api/login` y copia el `token`.
2. Pulsa **Authorize**, pégalo y acepta.

`JWT_SECRET` (mínimo 32 caracteres) es opcional: sin ella, hay que volver a entrar tras cada reinicio.

## Rutas

| Método | Ruta | Qué hace | Quién |
|---|---|---|---|
| POST | /api/login | Entrega el token | Todos |
| GET | /api/productos | Lista los productos | Ambos roles |
| GET | /api/productos/{id} | Muestra uno | Ambos roles |
| POST | /api/productos | Crea | ADMIN |
| PUT | /api/productos/{id} | Edita | ADMIN |
| DELETE | /api/productos/{id} | Elimina, si no tiene movimientos | ADMIN |
| GET | /api/productos/por-reponer | Lista los que están bajo su mínimo | ADMIN |
| POST | /api/movimientos | Registra una entrada o salida | Ambos roles |
| GET | /api/movimientos?productoId=1 | Historial de un producto | ADMIN |
| GET | /api/usuarios | Lista los usuarios | ADMIN |
| POST | /api/usuarios | Crea un usuario | ADMIN |

Ejemplo para crear:

```json
{ "codigo": "GAS-001", "nombre": "Gaseosa 500ml", "precio": 3.50, "stockMinimo": 10 }
```
