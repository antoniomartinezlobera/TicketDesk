# TicketDesk — Gestión de incidencias informáticas

**Proyecto Final — Desarrollo de Aplicaciones Multiplataforma (DAM)**

**Autor:** Antonio Martínez Lobera  
**Tecnologías:** Java 21, JavaFX 21, MySQL, JDBC y Maven  
**Entorno de desarrollo:** Eclipse IDE

## 1. Descripción del proyecto

TicketDesk es una aplicación de escritorio desarrollada para gestionar incidencias informáticas de manera sencilla y organizada.

El objetivo del proyecto es permitir que los usuarios registren problemas técnicos, consulten su estado y realicen un seguimiento de las incidencias. Además, cuenta con un panel de administración para gestionar las solicitudes, los usuarios y las categorías.

La aplicación dispone de dos roles, **USUARIO** y **ADMIN**, con diferentes permisos de acceso.

## 2. Funcionalidades principales

### Usuarios

- Registro de nuevas cuentas.
- Inicio y cierre de sesión.
- Creación de incidencias con título, descripción, categoría y prioridad.
- Consulta de las incidencias propias.
- Búsqueda y filtrado por título, estado, prioridad y categoría.
- Visualización del detalle de cada incidencia.

### Administradores

Además de las funcionalidades anteriores, los administradores pueden:

- Consultar todas las incidencias registradas.
- Editar incidencias y modificar su estado.
- Eliminar incidencias mediante confirmación.
- Crear, modificar y eliminar categorías.
- Consultar los usuarios registrados.
- Modificar el nombre, el rol y el estado de las cuentas.

### Panel de incidencias

El panel principal incluye indicadores que muestran:

- Incidencias pendientes.
- Incidencias en proceso.
- Incidencias resueltas.
- Incidencias de prioridad alta que todavía no están resueltas.

## 3. Tecnologías utilizadas

| Tecnología | Utilización |
|---|---|
| Java 21 | Desarrollo de la aplicación |
| JavaFX 21 | Interfaz gráfica |
| MySQL 8+ | Base de datos relacional |
| JDBC | Comunicación entre Java y MySQL |
| Maven | Gestión de dependencias y ejecución |
| BCrypt | Protección de las contraseñas |
| CSS | Diseño y personalización de la interfaz |
| Eclipse IDE | Entorno de desarrollo |

## 4. Estructura del proyecto

```text
TicketDesk/
├── pom.xml
├── README.md
├── sql/
│   └── ticketdesk.sql
├── src/
│   ├── main/
│   │   ├── java/es/ticketdesk/
│   │   │   ├── Main.java
│   │   │   ├── FormatoIncidencias.java
│   │   │   ├── dao/
│   │   │   ├── db/
│   │   │   ├── model/
│   │   │   ├── security/
│   │   │   └── validation/
│   │   └── resources/
│   │       └── ticketdesk.css
│   └── test/
│       └── java/es/ticketdesk/validation/
├── scripts/
│   └── PROBAR_VALIDACIONES.bat
└── docs/
```

El código está organizado en clases de modelo, acceso a datos (DAO), seguridad, validaciones y gestión de la interfaz.

Las vistas se construyen mediante JavaFX y se personalizan con CSS. La aplicación se comunica directamente con MySQL mediante JDBC, sin utilizar una API REST.

## 5. Requisitos para ejecutar la aplicación

Antes de ejecutar TicketDesk es necesario disponer de:

- JDK 21.
- Apache Maven.
- MySQL Server 8 o posterior.
- Eclipse IDE con soporte Maven, si se utiliza este entorno.
- MySQL Workbench, recomendado para preparar y consultar la base de datos.

## 6. Instalación y configuración

### 6.1. Descargar el proyecto

Clonar el repositorio mediante Git:

```bash
git clone https://github.com/antoniomartinezlobera/TicketDesk.git
```

También se puede descargar el proyecto en formato ZIP desde GitHub.

### 6.2. Preparar MySQL

1. Iniciar el servidor MySQL.
2. Abrir MySQL Workbench.
3. Ejecutar el archivo `sql/ticketdesk.sql`.
4. Comprobar que se ha creado la base de datos `ticketdesk`.

El script crea las tablas:

- `usuario`
- `categoria`
- `incidencia`

También incorpora cuatro categorías iniciales: Hardware, Software, Redes y Acceso.

### 6.3. Ejecutar TicketDesk

Desde una terminal situada en la carpeta principal del proyecto:

```bash
mvn clean javafx:run
```

También se puede importar como proyecto Maven en Eclipse y ejecutarlo mediante una configuración Maven con el objetivo:

```text
clean javafx:run
```

### 6.4. Configurar la conexión

La aplicación intenta conectarse a una base de datos MySQL local.

Si no consigue establecer la conexión, muestra una ventana desde la que se pueden introducir:

- URL de conexión JDBC.
- Usuario de MySQL.
- Contraseña de MySQL.

La contraseña introducida en esta ventana se mantiene durante la ejecución de la aplicación y no se guarda en los archivos del proyecto.

También se pueden utilizar las variables de entorno `TICKETDESK_DB_URL`, `TICKETDESK_DB_USER` y `TICKETDESK_DB_PASSWORD`.

## 7. Configuración inicial del administrador

Las cuentas nuevas se registran con el rol `USUARIO`.

Para preparar el primer administrador en una instalación local, se puede registrar una cuenta y posteriormente modificar su rol desde MySQL Workbench:

```sql
USE ticketdesk;

UPDATE usuario
SET rol = 'ADMIN'
WHERE email = 'correo@ejemplo.com';
```

Es necesario sustituir el correo del ejemplo por el de la cuenta registrada.

Al volver a iniciar sesión, estarán disponibles las opciones de administración.

## 8. Seguridad y validaciones

TicketDesk incorpora diferentes medidas para controlar el acceso y validar los datos:

- Almacenamiento de contraseñas mediante BCrypt.
- Uso de `PreparedStatement` en las consultas SQL.
- Validación de nombres, correos electrónicos y contraseñas.
- Comprobación de los campos obligatorios de las incidencias.
- Restricciones según el rol del usuario.
- Limitación de las consultas de incidencias para que los usuarios normales solo puedan acceder a las suyas.
- Confirmación antes de eliminar una incidencia.
- Mensajes de error para informar de operaciones incorrectas, como registrar un correo electrónico que ya existe.

## 9. Pruebas y comprobaciones

El proyecto incluye 22 comprobaciones automatizadas de validación que permiten comprobar diferentes entradas válidas e incorrectas, sin necesidad de conectar con MySQL.

En Windows se pueden ejecutar mediante:

```text
scripts/PROBAR_VALIDACIONES.bat
```

Estas comprobaciones son independientes de las pruebas de funcionamiento de la interfaz y de la conexión real con la base de datos.

Para verificar el funcionamiento completo de TicketDesk también es necesario comprobar el registro, el inicio de sesión, la creación de incidencias, su persistencia en MySQL y las operaciones de administración.

## 10. Alcance y limitaciones

TicketDesk está desarrollado como una aplicación de escritorio orientada a un entorno local.

La conexión con la base de datos se realiza directamente mediante JDBC. Para su utilización en un entorno distribuido o con múltiples equipos sería conveniente incorporar una capa servidor y reforzar la gestión de sesiones y permisos.

Las comprobaciones automáticas incluidas se centran en las validaciones. No sustituyen las pruebas de integración con MySQL ni las pruebas manuales de la interfaz JavaFX.

## 11. Contexto académico

Este proyecto se ha desarrollado en el marco del ciclo formativo de grado superior de Desarrollo de Aplicaciones Multiplataforma (DAM).

El repositorio contiene el código fuente, la estructura de la base de datos y los recursos necesarios para ejecutar y revisar la aplicación.

La documentación final debe reflejar las funcionalidades y pruebas realmente realizadas, así como el uso de herramientas de apoyo conforme a las indicaciones del centro educativo.
