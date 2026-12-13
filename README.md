# TicketDesk — Entrega Parcial 2 (DAM)

**Versión revisada:** 1.1 (16/11/2026).

**Proyecto:** Aplicación de escritorio para gestionar incidencias informáticas.
**Autor del proyecto académico:** Antonio Martínez Lobera.
**Stack:** Java 21, JavaFX 21, JDBC, MySQL 8+, Maven y Eclipse.
**Arquitectura:** modelos + DAO (capa de datos y reglas de permisos) + controlador de navegación/vistas JavaFX. En esta versión no existe una API REST: se trata de una **aplicación de escritorio** que se conecta a MySQL por JDBC, conforme a la Entrega 1.

> Este código es una **base de apoyo**. La guía de CESUR indica que la IA no puede sustituir el trabajo propio del alumnado y advierte de anulación si la mayoría del trabajo es generado por IA. Revisa, comprende, modifica y prueba cada apartado antes de integrarlo en tu proyecto o presentarlo como propio.

## 1. Requisitos previos (Windows)

1. **JDK 21**, y tenerlo configurado como JRE del proyecto en Eclipse.
2. **Eclipse IDE for Java Developers** con integración **Maven (m2e)**, normalmente incluida.
3. **MySQL Server 8 o posterior** y **MySQL Workbench**.
4. Acceso a Internet la primera vez que Maven descarga JavaFX, MySQL Connector/J y BCrypt.

## 2. Crear la base de datos

1. Abre MySQL Workbench y conecta a tu servidor MySQL local.
2. Abre `sql/ticketdesk.sql` y pulsa el icono del rayo para ejecutarlo.
3. Verifica la creación de las tablas con:

```sql
USE ticketdesk;
SHOW TABLES;
SELECT * FROM categoria;
```

Tablas esperadas: `usuario`, `categoria` e `incidencia`. Se crean cuatro categorías iniciales.

## 3. Configurar la conexión

La aplicación usa por defecto:

- `TICKETDESK_DB_URL`: `jdbc:mysql://localhost:3306/ticketdesk?useUnicode=true&characterEncoding=UTF-8&connectionTimeZone=LOCAL`
- `TICKETDESK_DB_USER`: `root`
- `TICKETDESK_DB_PASSWORD`: cadena vacía

**Novedad de la versión revisada:** la aplicación comprueba MySQL al arrancar. Si no puede conectar, abre automáticamente la ventana **Configurar MySQL**. Introduce el usuario (`root` en instalaciones habituales) y la contraseña de tu servidor local. La contraseña no queda guardada en los archivos de este proyecto. También se puede abrir esa ventana desde el enlace **Configurar MySQL** en el inicio de sesión.

Si prefieres no escribir la contraseña al abrir la aplicación, puedes configurar estas variables de entorno en una terminal PowerShell **antes** de lanzar Maven:

```powershell
$env:TICKETDESK_DB_USER = 'root'
$env:TICKETDESK_DB_PASSWORD = 'TU_CONTRASENA_LOCAL'
mvn javafx:run
```

Sustituye `TU_CONTRASENA_LOCAL` por tu contraseña y no la subas a GitHub. Alternativamente configura estas variables en la ejecución Maven de Eclipse desde **Run Configurations → Environment**. No es necesario escribir la contraseña en el código fuente.

Si cambias de host, puerto o nombre de base de datos, personaliza `TICKETDESK_DB_URL`.

## 4. Importar y ejecutar en Eclipse

1. Descomprime el ZIP del proyecto.
2. Abre Eclipse → **File → Import → Maven → Existing Maven Projects**.
3. Selecciona la carpeta `TicketDesk` que contiene `pom.xml` y pulsa **Finish**.
4. Comprueba que el JDK asignado al proyecto sea **Java 21**.
5. Si Eclipse muestra dependencias pendientes, haz clic derecho sobre el proyecto → **Maven → Update Project**.
6. En `pom.xml`, ejecuta **Run As → Maven build...** y escribe el objetivo `clean javafx:run` (sin las comillas). También puedes abrir una terminal en la carpeta del proyecto y ejecutar `mvn clean javafx:run`.
7. Se abrirá la ventana de **TicketDesk**. La primera pantalla permite iniciar sesión o registrar una cuenta. Si falla MySQL se abrirá una ventana para introducir la contraseña directamente, sin editar código ni configurar variables de Eclipse.
8. En Eclipse **no selecciones «Run As → Maven build...» cada vez** porque crea configuraciones nuevas. Desde **Run → Run Configurations... → Maven Build** crea una llamada `TicketDesk-MySQL` con `Goals: clean javafx:run`, pulsa `Apply` y reutilízala desde el triángulo verde `Run`. Si la versión anterior ya te funciona, sigue usando esa configuración.

> Si la app indica que MySQL no está disponible, comprueba que el servicio MySQL esté iniciado, que ejecutaste el SQL y que las credenciales de las variables de entorno coincidan.

## 5. Crear el primer administrador

Por seguridad, no se incluye ninguna cuenta con una contraseña fija.

1. Ejecuta la app y **registra un usuario nuevo** (el registro siempre crea rol `USUARIO`).
2. Cierra sesión y abre MySQL Workbench.
3. Ejecuta la siguiente consulta, sustituyendo el correo por el que acabas de registrar:

```sql
USE ticketdesk;
UPDATE usuario SET rol = 'ADMIN' WHERE email = 'tu-correo@ejemplo.com';
SELECT id_usuario, nombre, email, rol, activo FROM usuario;
```

4. Vuelve a iniciar sesión; ahora aparecerán los paneles de **Administración, Usuarios y Categorías**.

Este cambio manual inicial es un mecanismo de **arranque local**. Las altas posteriores no pueden escoger el rol de administrador desde el registro público.

## 6. Funcionalidades incluidas

| Función | Usuario | Administrador |
|---|---|---|
| Registro / inicio y cierre de sesión | Sí | Sí |
| Ver listado y detalle de incidencias | Solo las suyas | Todas |
| Crear incidencias (estado inicial Pendiente) | Sí | Sí |
| Buscar y filtrar por título, estado, prioridad, categoría | Sí | Sí |
| Modificar prioridad, categoría, estado y datos de una incidencia | No | Sí |
| Eliminar incidencias con confirmación | No | Sí |
| Crear, editar y eliminar categorías | No | Sí |
| Consultar, modificar rol y activar/desactivar usuarios | No | Sí |
| Persistencia MySQL mediante JDBC | Sí | Sí |

La contraseña se almacena con **BCrypt** (no en texto plano), y las consultas utilizan `PreparedStatement` para sus parámetros. Las comprobaciones de permisos de administración se aplican tanto en la interfaz como en los métodos DAO.

## 7. Estructura del proyecto

```
TicketDesk/
├── pom.xml
├── sql/
│   └── ticketdesk.sql
├── src/main/java/es/ticketdesk/
│   ├── Main.java             # JavaFX y navegación de vistas
│   ├── dao/                  # Acceso a datos y permisos
│   ├── db/                   # Conexión JDBC
│   ├── model/                # Usuario, categoría, incidencia
│   └── security/             # Hash BCrypt
├── src/main/resources/
│   └── ticketdesk.css       # Diseño naranja inspirado en los mockups
└── docs/
    └── ENTREGA_2_PASOS.md  # Evidencias y revisión pendiente
```

## 8. Comprobar que se guardan y recuperan datos

1. Registra un usuario y entra.
2. Crea una incidencia con título, categoría, prioridad y descripción.
3. Verifica que aparece en **Mis incidencias** con estado `Pendiente`.
4. Cierra la app y ábrela de nuevo. El registro debe seguir apareciendo.
5. En Workbench, ejecuta:

```sql
USE ticketdesk;
SELECT id_usuario, nombre, email, rol FROM usuario;
SELECT id_incidencia, titulo, prioridad, estado, fecha_creacion FROM incidencia;
```

6. Accede con una cuenta administradora y prueba modificar el estado a `Resuelta`, así como la búsqueda/filtros.

## 9. Limitaciones de esta versión

- La **versión original** ya se ejecutó en el equipo Windows del usuario: registro, acceso, creación, consulta, filtro y persistencia fueron comprobados con capturas. Esta **revisión 1.1 no ha sido ejecutada aquí con interfaz JavaFX/MySQL real**, por lo que debe probarse al menos una vez en tu PC. La descarga inicial de dependencias Maven exige conexión a Internet.
- Se han ejecutado **22 comprobaciones automatizadas** de validación y se han compilado modelos, DAO, JDBC y seguridad con Java 21 (para la librería externa BCrypt se usó un sustituto solo durante esa comprobación de compilación). No sustituye las pruebas de integración y de la interfaz de Windows.
- Puedes ejecutar las comprobaciones de validación con `scripts/PROBAR_VALIDACIONES.bat` cuando tengas el JDK 21 disponible en PATH.
- La interfaz construye vistas directamente en JavaFX con CSS, sin archivos FXML. La organización actual es un MVC simplificado; si se exige MVC estricto, separa las vistas y controladores en la siguiente iteración.
- Para entregar, revisa las instrucciones de tu tutora y **documenta tus propias pruebas y capturas**.
- La aplicación se plantea para uso local. Para un despliegue multiusuario real habría que introducir una capa servidor/API y controles de acceso adicionales.

## 10. Git y siguientes pasos

Si vas a crear un repositorio GitHub, evita subir credenciales, archivos locales de Eclipse y carpetas de compilación. Conviene hacer commits descriptivos al implementar y validar cada funcionalidad.

La **Entrega 3** se centra en pruebas, gestión de errores, estilo final y refactorización. Consulta `docs/ENTREGA_2_PASOS.md` para la lista de evidencias necesarias en la Entrega 2.
