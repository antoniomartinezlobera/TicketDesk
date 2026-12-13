CREATE DATABASE IF NOT EXISTS ticketdesk CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ticketdesk;
CREATE TABLE IF NOT EXISTS usuario (
 id_usuario INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(100) NOT NULL,
 email VARCHAR(150) NOT NULL UNIQUE, password_hash VARCHAR(255) NOT NULL,
 rol VARCHAR(20) NOT NULL DEFAULT 'USUARIO', activo TINYINT(1) NOT NULL DEFAULT 1,
 fecha_registro DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 CONSTRAINT chk_usuario_rol CHECK (rol IN ('USUARIO','ADMIN'))
);
CREATE TABLE IF NOT EXISTS categoria (
 id_categoria INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(80) NOT NULL UNIQUE,
 descripcion VARCHAR(255)
);
CREATE TABLE IF NOT EXISTS incidencia (
 id_incidencia INT AUTO_INCREMENT PRIMARY KEY, id_usuario INT NOT NULL,
 id_categoria INT NOT NULL, titulo VARCHAR(150) NOT NULL,
 descripcion TEXT NOT NULL, prioridad VARCHAR(10) NOT NULL,
 estado VARCHAR(20) NOT NULL DEFAULT 'Pendiente',
 fecha_creacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
 fecha_actualizacion DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 FOREIGN KEY(id_usuario) REFERENCES usuario(id_usuario),
 FOREIGN KEY(id_categoria) REFERENCES categoria(id_categoria),
 CONSTRAINT chk_incidencia_prioridad CHECK (prioridad IN ('Baja','Media','Alta')),
 CONSTRAINT chk_incidencia_estado CHECK (estado IN ('Pendiente','En proceso','Resuelta'))
);
INSERT IGNORE INTO categoria(nombre,descripcion) VALUES
('Hardware','Ordenadores y periféricos'),('Software','Programas y aplicaciones'),
('Redes','Conectividad e Internet'),('Acceso','Usuarios y permisos');
