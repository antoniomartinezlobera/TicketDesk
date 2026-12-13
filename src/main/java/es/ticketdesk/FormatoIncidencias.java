package es.ticketdesk;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class FormatoIncidencias {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private FormatoIncidencias() {
    }

    public static String formatearFecha(String fecha) {
        if (fecha == null || fecha.isBlank()) {
            return "";
        }

        try {
            return LocalDateTime
                    .parse(fecha.trim().replace(' ', 'T'))
                    .format(FORMATO_FECHA);
        } catch (DateTimeParseException ex) {
            return fecha;
        }
    }

    public static String textoContador(int cantidad) {
        return cantidad
                + (cantidad == 1
                    ? " incidencia registrada"
                    : " incidencias registradas")
                + " · Doble clic para ver el detalle";
    }
}
