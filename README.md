# Sonido Vivo

Aplicación full stack para una tienda de instrumentos y equipos musicales. Incluye un catálogo conectado a una API REST, administración de productos y clientes, carrito de compras y gestión de ventas.

## Tecnologías

### Frontend
- React 19
- Vite
- React Router
- Axios
- Bootstrap 5
- Vitest y Testing Library

### Backend

- Java 21
- Spring Boot
- Spring Security con JWT
- Spring Data JPA
- MySQL
- Flyway
- Swagger/OpenAPI
- Maven

## Estructura del proyecto

```text
Sonido Vivo/
├── README.md
├── seed-demo-users.example.sql
├── SonidoVivoReactFront/  # Aplicación React
└── SonidoVivoReactBack/   # API REST Spring Boot
```

## Requisitos previos

Instala antes de ejecutar el proyecto:

- Node.js 18 o superior
- Java 21
- Maven, o usa el wrapper incluido
- MySQL
- Git

## Configuración de MySQL

Crea la base de datos antes de iniciar el backend:

```sql
CREATE DATABASE IF NOT EXISTS sonidovivo
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

El backend usa actualmente esta configuración en `SonidoVivoReactBack/src/main/resources/application.properties`:

```properties
server.port=8080
server.servlet.context-path=/api/v1
spring.datasource.url=jdbc:mysql://localhost:3306/sonidovivo
spring.datasource.username=root
spring.datasource.password=
```

Si tu usuario o contraseña de MySQL son diferentes, modifícalos antes de iniciar la aplicación. No hay contraseñas reales publicadas en el repositorio

### Seguridad y cuentas de presentación

El backend requiere una clave Base64 de al menos 32 bytes aleatorios (256 bits) para firmar y validar los JWT con HS256. En desarrollo local no necesitas configurarla: si `JWT_SECRET` no está definida, el perfil local genera una clave automáticamente y la guarda fuera del repositorio en `%LOCALAPPDATA%\SonidoVivo\jwt-secret.txt` (o en `~/.sonidovivo/jwt-secret.txt` en otros sistemas). Se reutiliza en los siguientes inicios, también desde IntelliJ.(No es necesario seguir estos pasos uno puede crearlas como se ve mas abajo)

No borres ni compartas el archivo de clave local. Si lo eliminas, se generará una nueva al iniciar y los tokens anteriores dejarán de ser válidos; los usuarios tendrán que iniciar sesión de nuevo. Los tokens duran una hora. En producción activa un perfil distinto de `local` y configura `JWT_SECRET` mediante el gestor de secretos del entorno; el backend se negará a iniciar si falta.

Flyway crea la tabla `usuarios`. El registro público `POST /api/v1/auth/register` crea una cuenta CLIENT y su perfil asociado; el correo usado para iniciar sesión debe estar incluido en `cliente.emails`.

#### Cuentas de presentación

El archivo `seed-demo-users.example.sql` es una plantilla sin credenciales reales. Para preparar cuentas locales, copia la plantilla a `seed-demo-users.sql` y reemplaza los dos marcadores BCrypt por hashes propios. El archivo local está excluido de Git para evitar publicar credenciales:

```powershell
Copy-Item .\seed-demo-users.example.sql .\seed-demo-users.sql
```

Genera cada hash con Spring Security. Desde PowerShell:

```powershell
cd SonidoVivoReactBack
.\mvnw.cmd compile dependency:build-classpath "-Dmdep.outputFile=target\security-classpath.txt"
$classpath = "target\classes;" + (Get-Content target\security-classpath.txt -Raw).Trim()
jshell --class-path $classpath
```

En JShell, genera un hash por cuenta con la contraseña local que quieras usar (mínimo 8 caracteres):

```java
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
new BCryptPasswordEncoder().encode("TU_CLAVE_LOCAL")
```

Pega cada resultado en el marcador correspondiente del archivo local. Inicia el backend al menos una vez para que Flyway cree las tablas y luego ejecuta `seed-demo-users.sql` desde MySQL Workbench, conectado a la base `sonidoVivo`. El seed conserva perfiles existentes y restablece las contraseñas al volver a ejecutarse.

| Rol | Correo | Contraseña |
|---|---|---|
| ADMIN | `admin@sonidovivo.cl` | Definida localmente |
| CLIENT | `prueba1@sonidovivo.cl` | Definida localmente |

Las contraseñas se almacenan en la base de datos como hashes BCrypt. Uso de cuentas para uso local (terrible idea si fuera produccion)

Las migraciones de Flyway se ejecutan automáticamente desde:

```text
SonidoVivoReactBack/src/main/resources/db/migration/
```

## Ejecutar el backend

Desde Windows PowerShell:

```powershell
cd SonidoVivoReactBack
.\run-local.ps1
```

El script prepara o reutiliza la clave JWT local y luego ejecuta `.\mvnw.cmd spring-boot:run`. Si PowerShell bloquea la ejecución del script, puedes iniciarlo así:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\run-local.ps1
```

### Iniciar backend y frontend juntos

El script `start-local.ps1` de la raíz abre ambos servidores en terminales separadas. Después de cargar las cuentas de presentación con el seed, inicia sesión con una de ellas:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\start-local.ps1
```

Cierra cualquier servidor que ya esté usando los puertos 8080 o 5173 antes de ejecutar el script.

Para iniciar directamente con Maven en lugar del script, primero configura una variable de entorno `JWT_SECRET` válida. El backend fallará al iniciar si la clave falta, no es Base64 válido o representa menos de 32 bytes.

### Ejecutar el backend desde IntelliJ IDEA

Abre `SonidoVivoReactBack` como proyecto Maven y ejecuta `cl.duoc.SonidoVivoReact.SonidoVivoReactApplication` desde IntelliJ. No necesitas configurar `JWT_SECRET` ni ejecutar antes el script: el perfil local crea y reutiliza la clave automáticamente. En producción, configura `JWT_SECRET` y activa un perfil distinto de `local`.

El backend quedará disponible en:

- API: http://localhost:8080/api/v1
- Swagger: http://localhost:8080/api/v1/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api/v1/api-docs

### Comandos útiles del backend

Compilar sin ejecutar pruebas:

```powershell
.\mvnw.cmd test -DskipTests
```

Ejecutar todas las pruebas:

```powershell
.\mvnw.cmd test
```

La capa de testing del backend incluye:

- Pruebas unitarias de `ClienteService`, `ProductoService` y `VentaService` con Mockito.
- Pruebas de controladores con `MockMvc` y validación de parámetros y JSON.
- Pruebas de excepciones y respuestas HTTP centralizadas.
- Prueba de carga del contexto Spring con MySQL.
- Ejecución automática en GitHub Actions para cada push o pull request hacia `main`.

## Ejecutar el frontend

En Visual Studio Code, abre una terminal desde la raíz del proyecto:

```powershell
cd SonidoVivoReactFront
npm install
npm run dev
```

Abre la aplicación en:

- http://localhost:5173/

La portada muestra hasta seis productos disponibles y `/productos` muestra el catálogo completo. Ambas vistas cargan los productos desde el backend y no incluyen productos sin stock.

### Comandos útiles del frontend

```powershell
npm run build
npm run lint
npm test -- --run
npm run preview
```

## Endpoints principales

Todos los endpoints usan el contexto `/api/v1`.

### Productos

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/productos` | Lista todos los productos |
| GET | `/productos/disponibles` | Lista productos con stock disponible |
| GET | `/productos/{id}` | Obtiene un producto |
| POST | `/productos` | Crea un producto |
| PUT | `/productos/{id}` | Actualiza un producto |
| DELETE | `/productos/{id}` | Elimina un producto |

### Clientes

| Método | Endpoint | Descripción |
|---|---|---|
| GET | `/clientes` | Lista todos los clientes |
| GET | `/clientes/{id}` | Obtiene un cliente |
| POST | `/clientes` | Registra un cliente |
| PUT | `/clientes/{id}` | Actualiza un cliente |
| DELETE | `/clientes/{id}` | Elimina un cliente |

### Ventas

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/ventas` | Procesa una compra y descuenta stock |
| GET | `/ventas/{id}` | Obtiene una venta |
| GET | `/ventas/historial/{clienteId}` | Consulta el historial de un cliente |
| DELETE | `/ventas/{id}` | Cancela una venta y restaura el stock |

## Ejemplo de compra de un cliente

El cliente autenticado envía los productos y cantidades. El backend obtiene el ID del cliente desde el JWT, no del cuerpo de la solicitud.

```json
{
  "items": [
    {
      "productoId": 1,
      "cantidad": 2
    }
  ]
}
```

Solo el administrador envía además `clienteId` para registrar una venta a nombre de un cliente.

## Swagger

Swagger permite explorar y probar los endpoints directamente desde el navegador:

http://localhost:8080/api/v1/swagger-ui.html

Desde Swagger puedes:

1. Seleccionar una sección: Clientes, Productos o Ventas.
2. Abrir el endpoint que quieres probar.
3. Pulsar **Try it out**.
4. Completar el cuerpo o los parámetros.
5. Ejecutar la solicitud y revisar el código HTTP y la respuesta.

`POST /auth/login` y `POST /auth/register` son públicos; el catálogo `GET /productos/**` también. `POST /ventas` permite comprar a CLIENT y ADMIN; para CLIENT, el backend toma el cliente del JWT. El resto de `/ventas/**`, `/clientes/**` y las modificaciones de productos requieren rol ADMIN. El frontend guarda el token de sesión y lo envía como `Authorization: Bearer <token>`.

## Instalación desde GitHub

```powershell
git clone https://github.com/CMDR-Hans/Fullstack2.git
cd Fullstack2
```

Luego configura MySQL e inicia el backend y el frontend siguiendo los pasos anteriores.

## Recomendaciones

- Ejecuta MySQL antes del backend.
- El frontend espera que el backend esté activo en el puerto `8080`.
- Los productos públicos deben cargar desde `/productos/disponibles` o `/productos`.
- Las migraciones no deben modificarse después de aplicarse en la base de datos; si necesitas cambios, crea una nueva migración con una versión superior.
