package es.ticketdesk.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Conexión JDBC local. No almacena contraseñas dentro del proyecto. */
public final class Database {
    private static String url = System.getenv().getOrDefault("TICKETDESK_DB_URL",
            "jdbc:mysql://localhost:3306/ticketdesk?useUnicode=true&characterEncoding=UTF-8&connectionTimeZone=LOCAL");
    private static String user = System.getenv().getOrDefault("TICKETDESK_DB_USER", "root");
    private static String password = System.getenv().getOrDefault("TICKETDESK_DB_PASSWORD", "");

    private Database() { }

    public static synchronized String url() { return url; }
    public static synchronized String user() { return user; }

    /** Permite configurar credenciales desde la aplicación si no existen variables de entorno. */
    public static synchronized void configure(String newUrl, String newUser, String newPassword) {
        if (newUrl == null || !newUrl.startsWith("jdbc:mysql://"))
            throw new IllegalArgumentException("La URL debe comenzar por jdbc:mysql://");
        if (newUser == null || newUser.isBlank())
            throw new IllegalArgumentException("Introduce el usuario de MySQL.");
        url = newUrl.trim();
        user = newUser.trim();
        password = newPassword == null ? "" : newPassword;
    }

    public static synchronized Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
