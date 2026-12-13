package es.ticketdesk.validation;

import java.util.Locale;
import java.util.Set;

/** Validaciones puras, reutilizadas en la capa DAO (no dependen de JavaFX ni de MySQL). */
public final class Validators {
    private static final Set<String> PRIORITIES = Set.of("Baja", "Media", "Alta");
    private static final Set<String> STATUSES = Set.of("Pendiente", "En proceso", "Resuelta");
    private static final Set<String> ROLES = Set.of("USUARIO", "ADMIN");

    private Validators() { }

    public static String name(String value, int maxLength, String label) {
        if (value == null || value.isBlank() || value.strip().length() > maxLength)
            throw new IllegalArgumentException(label + " debe tener entre 1 y " + maxLength + " caracteres.");
        return value.strip();
    }

    public static String email(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("El correo es obligatorio.");
        String normalized = value.strip().toLowerCase(Locale.ROOT);
        if (normalized.length() > 150 || !normalized.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$"))
            throw new IllegalArgumentException("Introduce una dirección de correo válida.");
        return normalized;
    }

    public static void password(String value) {
        if (value == null || value.length() < 8)
            throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres.");
    }

    public static void ticket(String title, String description, String priority, String status) {
        name(title, 150, "El título");
        if (description == null || description.isBlank())
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        if (priority == null || !PRIORITIES.contains(priority))
            throw new IllegalArgumentException("Selecciona una prioridad válida.");
        if (status == null || !STATUSES.contains(status))
            throw new IllegalArgumentException("Selecciona un estado válido.");
    }

    public static void role(String value) {
        if (value == null || !ROLES.contains(value)) throw new IllegalArgumentException("Rol inválido.");
    }
}
