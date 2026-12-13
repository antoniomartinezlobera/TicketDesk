# TicketDesk v1.1 — revisión de estabilidad

## Cambios aplicados

- Pantalla de configuración JDBC (URL, usuario y contraseña) cuando falla la conexión inicial. No es necesario volver a crear la configuración Maven cada vez que se pierdan variables de entorno.
- Acceso a «Configurar MySQL» desde la pantalla de login.
- Ajustes de tamaño de formulario para reducir los textos cortados.
- Diálogos de error más amplios para leer el detalle de SQL.
- Validación reutilizable en DAO de usuarios, incidencias y categorías (incluidos valores nulos).
- 22 comprobaciones automatizadas independientes de la base de datos.

## Qué se ha comprobado

- Compilan con Java 21 los modelos, los DAO, el código de conexión, las validaciones y la clase de seguridad usando una clase de sustitución para la dependencia externa BCrypt exclusivamente durante la comprobación local.
- Pasan 22 pruebas de validación de cadenas, correo, contraseña, rol, estados y prioridades.
- El usuario había demostrado mediante capturas en Windows que la versión inicial abre JavaFX, crea una cuenta e incidencia, busca por título y conserva los registros entre ejecuciones.

## Qué aún debe verificarse en Windows

- Ejecución completa de esta versión revisada (`clean javafx:run`).
- Inicio de sesión sin variables de entorno (debe aparecer el cuadro de configuración MySQL).
- Cambio del estado de una incidencia desde una cuenta de administrador.
- Gestión de usuarios/categorías y eliminación con confirmación.

## Uso en Eclipse si ya estaba instalada la versión anterior

La carpeta nueva incluye el proyecto completo. También se incluye por separado un ZIP de actualización que solo cambia archivos de código y estilo, conservando `sql/ticketdesk.sql` y la base de datos ya creada. Copia el contenido de `TicketDesk/` encima de tu proyecto anterior con Eclipse y la app cerrados, aceptando reemplazar archivos. Usa la configuración Maven que ya tenías y no ejecutes el SQL de nuevo.
