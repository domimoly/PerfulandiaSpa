<div align="center">

# Perfulandia SPA

### Backend en microservicios (Spring Boot + MySQL)

API REST para el control de ventas, inventario y atención de clientes de una tienda de perfumes con varias sucursales.

![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java](https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Cloud](https://img.shields.io/badge/Spring_Cloud-Gateway_+_Eureka-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-Migraciones-CC0200?style=for-the-badge&logo=flyway&logoColor=white)
![JWT](https://img.shields.io/badge/JWT-Auth-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Swagger](https://img.shields.io/badge/Swagger-OpenAPI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)
![JUnit](https://img.shields.io/badge/JUnit_+_Mockito-Pruebas-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?style=for-the-badge&logo=docker&logoColor=white)

</div>

**Asignatura:** DSY1103 – Desarrollo FullStack I · Duoc UC · 2026.

## Equipo

| Integrante | Servicios a cargo |
|---|---|
| **Dominga Ruiz** ([domimoly](https://github.com/domimoly)) | Categorías, productos, proveedores, inventario y cupones |
| **Armando Rosselot** | Órdenes, devoluciones y sucursales |
| **Fabián Mondaca** | Usuarios, clientes, reseñas y tickets de soporte |

La autenticación, el Gateway, Eureka y Docker Compose se trabajaron entre los tres.

## 1. Contexto del proyecto

Perfulandia SPA empezó con una sucursal en el Barrio Meiggs de Santiago y creció a Concepción y Viña del Mar. Su sistema monolítico dejó de dar abasto: se volvió lento, se cae y pone en riesgo la consistencia de los datos.

La solución separa cada área del negocio en **un microservicio con su propia base de datos**. Todos se registran en **Eureka**, se accede a ellos por un único **API Gateway** y comparten la autenticación con JWT que emite `ms-auth`.

## 2. Microservicios implementados

Cada carpeta de `Microservicios_PerfulandiaSpa` es un proyecto Spring Boot independiente.

| Microservicio | Puerto | Base de datos | Qué hace |
|---|---|---|---|
| `ms-eureka` | 8761 | — | Registro y descubrimiento de los servicios |
| `ms-gateway` | 8082 | — | Entrada única: reenvía cada ruta al servicio que corresponde |
| `ms-auth` | 8083 | `ms-user` | Registro e inicio de sesión; emite el JWT |
| `ms-categoria` | 8084 | `ms-categoria` | Categorías de productos |
| `ms-cliente` | 8085 | `ms-cliente` | Clientes y su dirección de envío (consulta a `ms-usuario`) |
| `ms-cupon-descuento` | 8086 | `ms-cupon-descuento` | Cupones por categoría, con porcentaje y vencimiento (consulta a `ms-categoria`) |
| `ms-devolucion` | 8087 | `ms-devolucion` | Devoluciones, con motivo y estado |
| `ms-inventario` | 8088 | `ms-inventario` | Stock y stock mínimo por sucursal (consulta a `ms-producto`, `ms-sucursal` y `ms-proveedor`) |
| `ms-orden` | 8089 | `ms-orden` | Órdenes de compra, con total y descuento aplicado |
| `ms-producto` | 8090 | `ms-producto` | Catálogo de productos (consulta a `ms-categoria`) |
| `ms-proveedor` | 8091 | `ms-proveedor` | Proveedores (consulta a `ms-producto` y `ms-sucursal`) |
| `ms-resena` | 8092 | `ms-resena` | Puntuación y comentarios de los usuarios (consulta a `ms-usuario`) |
| `ms-sucursal` | 8093 | `ms-sucursal` | Sucursales, con horario y políticas |
| `ms-ticket-soporte` | 8094 | `ms-ticket-soporte` | Tickets de atención al cliente (consulta a `ms-cliente`) |
| `ms-usuario` | 8095 | `ms-usuario` | Datos de los usuarios |

Las tablas y los datos de ejemplo se crean con migraciones de Flyway al iniciar cada servicio.

## 3. Rutas principales (Gateway)

Todas las solicitudes entran por `http://localhost:8082` y el Gateway encuentra el servicio en Eureka:

| Ruta | Microservicio |
|---|---|
| `/auth/**` | `ms-auth` |
| `/api/v2/categorias/**` | `ms-categoria` |
| `/api/v2/clientes/**` | `ms-cliente` |
| `/api/v2/cupones/**` | `ms-cupon-descuento` |
| `/api/v2/devoluciones/**` | `ms-devolucion` |
| `/api/v2/inventarios/**` | `ms-inventario` |
| `/api/v2/ordenes/**` | `ms-orden` |
| `/api/v2/productos/**` | `ms-producto` |
| `/api/v2/proveedores/**` | `ms-proveedor` |
| `/api/v2/resenas/**` | `ms-resena` |
| `/api/v2/sucursales/**` | `ms-sucursal` |
| `/api/v2/tickets/**` | `ms-ticket-soporte` |
| `/api/v2/usuarios/**` | `ms-usuario` |

Los 12 servicios de negocio tienen las mismas operaciones:

| Método | Ruta | Qué hace |
|---|---|---|
| `GET` | `/api/v2/{recurso}` | Lista todos |
| `GET` | `/api/v2/{recurso}/{id}` | Busca uno por su id |
| `POST` | `/api/v2/{recurso}` | Crea |
| `PUT` | `/api/v2/{recurso}/{id}` | Modifica |
| `DELETE` | `/api/v2/{recurso}/{id}` | Elimina |

## Documentación Swagger / OpenAPI

| Microservicio | Dirección |
|---|---|
| `ms-auth` | <http://localhost:8083/swagger-ui.html> |
| `ms-categoria` | <http://localhost:8084/swagger-ui.html> |
| `ms-cliente` | <http://localhost:8085/swagger-ui.html> |
| `ms-cupon-descuento` | <http://localhost:8086/swagger-ui.html> |
| `ms-devolucion` | <http://localhost:8087/swagger-ui.html> |
| `ms-inventario` | <http://localhost:8088/swagger-ui.html> |
| `ms-orden` | <http://localhost:8089/swagger-ui.html> |
| `ms-producto` | <http://localhost:8090/swagger-ui.html> |
| `ms-proveedor` | <http://localhost:8091/swagger-ui.html> |
| `ms-resena` | <http://localhost:8092/swagger-ui.html> |
| `ms-sucursal` | <http://localhost:8093/swagger-ui.html> |
| `ms-ticket-soporte` | <http://localhost:8094/swagger-ui.html> |
| `ms-usuario` | <http://localhost:8095/swagger-ui.html> |

Para probar endpoints protegidos: `POST /auth/register` o `POST /auth/login` en `ms-auth` entrega el token, que se envía en el encabezado `Authorization: Bearer <token>`. El mismo token sirve en todos los servicios y dura 1 hora; `POST /auth/refresh` lo renueva durante 24 horas sin volver a iniciar sesión.

## Roles

| Rol | Permisos |
|---|---|
| **USER** | Consulta la información de todos los servicios y publica reseñas |
| **ADMIN** | Además crea, modifica y elimina en todos los servicios |

Solo `/auth/**` y Swagger se pueden usar sin token.

Toda cuenta que se registra queda con rol **USER**. La cuenta `admin` se crea al iniciar `ms-auth`, con la contraseña que se escribe en `ADMIN_PASSWORD`.

## Secretos

No se guardan en el repositorio. Las claves de las bases de datos, la que firma los tokens (`JWT_SECRET`, la misma para los 13 servicios) y la contraseña de la cuenta `admin` (`ADMIN_PASSWORD`) se escriben en un archivo `.env`, que se crea a partir de `.env.example`.

## Pruebas

Los 12 servicios de negocio tienen pruebas con JUnit y Mockito, separadas en tres capas. `ms-auth` prueba el registro y la renovación de la sesión.

| Capa | Qué prueba |
|---|---|
| Servicio | La lógica de negocio, con repositorios simulados |
| Repositorio | La persistencia, con una base H2 en memoria |
| Controlador | Los endpoints, con MockMvc |

En total son 215 pruebas en los 15 proyectos. Se ejecutan en la carpeta de cada servicio y dejan el informe de cobertura de JaCoCo en `target/site/jacoco/index.html`:

```powershell
cd Microservicios_PerfulandiaSpa\ms-categoria
.\mvnw.cmd clean test
```

La prueba que arranca el servicio completo necesita MySQL encendido y la variable `JWT_SECRET` definida.

## Instrucciones de ejecución

Requisitos: Docker Desktop en ejecución y JDK 17 o superior. Los comandos son de PowerShell.

**1. Clonar el repositorio y crear el `.env`** con claves propias (`JWT_SECRET` necesita al menos 32 caracteres):

```powershell
git clone https://github.com/domimoly/PerfulandiaSpa.git
cd PerfulandiaSpa\Microservicios_PerfulandiaSpa
Copy-Item .env.example .env
```

**2. Generar el `.jar` de cada servicio:**

```powershell
Get-ChildItem -Directory ms-* | ForEach-Object { Push-Location $_; .\mvnw.cmd -q clean package -DskipTests; Pop-Location }
```

**3. Construir y levantar todo.** Son 28 contenedores: 15 servicios y 13 bases de datos.

```powershell
docker compose up -d --build
```

**4. Comprobar** que los servicios aparezcan registrados en Eureka: <http://localhost:8761>. Desde ahí la API responde en <http://localhost:8082>.

| Para qué | Comando |
|---|---|
| Ver el estado de los contenedores | `docker compose ps` |
| Ver los mensajes de un servicio | `docker compose logs ms-auth --tail 50` |
| Apagar todo y conservar los datos | `docker compose down` |
| Apagar todo y borrar los datos | `docker compose down -v` |

## Stack tecnológico

| Capa | Tecnología |
|---|---|
| Backend | Java 17+ (imágenes Docker con Java 21), Spring Boot 4.0, Spring Web, Spring Data JPA, Spring Security, HATEOAS, Bean Validation, Lombok |
| Arquitectura | Spring Cloud Gateway, Eureka y WebClient para las consultas entre servicios |
| Seguridad | JWT (JJWT), roles USER y ADMIN |
| Base de datos | MySQL 8 (una por servicio), migraciones con Flyway |
| Registro de eventos | Logback en formato JSON |
| Documentación | springdoc-openapi (Swagger UI) |
| Pruebas | JUnit, Mockito, MockMvc, H2 y JaCoCo |
| Despliegue | Docker y Docker Compose |
