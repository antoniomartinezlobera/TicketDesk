package es.ticketdesk.validation;

/** Pruebas automatizadas sin librerías adicionales (se ejecutan con javac/java). */
public class ValidationChecks {
    private static int passes = 0;

    private static void check(boolean condition) {
        if (!condition) throw new AssertionError("Comprobación incorrecta");
        passes++;
    }

    private static void fails(Runnable callback) {
        try { callback.run(); }
        catch (IllegalArgumentException expected) { passes++; return; }
        throw new AssertionError("Se esperaba IllegalArgumentException");
    }

    public static void main(String[] args) {
        check("Antonio".equals(Validators.name(" Antonio ", 100, "Nombre")));
        fails(() -> Validators.name(null, 100, "Nombre"));
        fails(() -> Validators.name("   ", 100, "Nombre"));
        fails(() -> Validators.name("a".repeat(101), 100, "Nombre"));
        check("prueba@example.com".equals(Validators.email(" PRUEBA@EXAMPLE.COM ")));
        fails(() -> Validators.email("mal@"));
        fails(() -> Validators.email(null));
        fails(() -> Validators.password(null));
        fails(() -> Validators.password("1234567"));
        Validators.password("12345678"); passes++;
        Validators.ticket("Impresora falla", "No imprime", "Baja", "Pendiente"); passes++;
        Validators.ticket("Equipo apagado", "No enciende", "Alta", "En proceso"); passes++;
        fails(() -> Validators.ticket("", "Descripción", "Media", "Pendiente"));
        fails(() -> Validators.ticket("Título", "  ", "Media", "Pendiente"));
        fails(() -> Validators.ticket("Título", "Descripción", "Urgente", "Pendiente"));
        fails(() -> Validators.ticket("Título", "Descripción", "Baja", "Finalizado"));
        fails(() -> Validators.ticket("Título", "Descripción", null, "Pendiente"));
        fails(() -> Validators.ticket("Título", "Descripción", "Baja", null));
        Validators.role("ADMIN"); passes++;
        Validators.role("USUARIO"); passes++;
        fails(() -> Validators.role("SUPERADMIN"));
        fails(() -> Validators.role(null));
        System.out.println("OK: " + passes + " comprobaciones de validación superadas.");
    }
}
