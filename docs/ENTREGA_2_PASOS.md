# Entrega Parcial 2 — TicketDesk (guion de trabajo y evidencias)

**Fecha límite indicada en la guía de la tutora:** 20/11/2026.

## Qué solicita la guía (página 6 de la guía, última página del PDF)

1. **Configuración del entorno:** IDE y estructura del repositorio GitHub/GitLab.
2. **Backend:** componentes principales creados y probados (la guía habla genéricamente de endpoints de API; TicketDesk es una app de escritorio que usa JDBC y DAOs, por lo que no presenta endpoints HTTP).
3. **Seguridad:** login, registro y control de acceso por roles.
4. **Conexión a BBDD:** evidencia de guardar y recuperar registros.
5. **Navegación base:** transición entre pantallas principales.

## Lista de comprobación real (marcar solo después de comprobarlo en tu ordenador)

- [ ] Creé el proyecto Maven en Eclipse con JDK 21.
- [ ] Ejecuté `sql/ticketdesk.sql` en MySQL Workbench y vi las tres tablas.
- [ ] Registré una cuenta normal y comprobé la existencia del registro en la tabla `usuario`.
- [ ] Intenté iniciar sesión con contraseña incorrecta y comprobé el mensaje.
- [ ] Inicié sesión correctamente con la cuenta normal.
- [ ] Creé una incidencia nueva y comprobé su aparición en MySQL.
- [ ] Cerré y abrí el programa: la incidencia se conserva.
- [ ] Comprobé que la cuenta normal solo ve sus incidencias.
- [ ] Preparé una cuenta administradora local y comprobé que aparecen sus opciones.
- [ ] Cambié el estado de una incidencia y comprobé su persistencia.
- [ ] Navegué por listado, creación, detalle, usuarios y categorías.
- [ ] Subí a GitHub solo el código sin contraseñas y registré mis cambios.

## Capturas recomendadas

- `01_eclipse_estructura.png`: árbol de paquetes en Eclipse.
- `02_workbench_tablas.png`: esquema MySQL con las tres tablas.
- `03_login.png`: pantalla de acceso.
- `04_registro.png`: pantalla de registro.
- `05_incidentes_usuario.png`: listado propio con datos reales.
- `06_creacion_incidente.png`: formulario y registro completado.
- `07_sql_persistencia.png`: SELECT en Workbench.
- `08_panel_admin.png`: vista global de administración.
- `09_usuarios.png`: edición de cuenta/rol.
- `10_categorias.png`: gestión de categorías.
- `11_github_repositorio.png`: repositorio con estructura del proyecto.

## Cómo documentarlo en la memoria

Continuar la Entrega 1 con las correcciones que haya hecho la tutora y añadir un nuevo capítulo: **«Entrega Parcial 2. Desarrollo»**. Se recomienda incluir el entorno, estructura de carpetas, conexión JDBC, autenticación BCrypt, control de roles, navegación, ejemplos concretos de SQL y capturas propias. Explicar las decisiones en primera persona, pero **solo cuando reflejen lo que realmente has implementado y probado**.

**Importante:** La guía limita expresamente el uso de IA a tareas de apoyo. Este proyecto ZIP no debe presentarse sin revisión, desarrollo propio y comprensión de todo el código. La documentación y evidencias deben reflejar tu trabajo real.
