package biblioteca;

import java.time.LocalDate;

/** Modelo inmutable de un libro del catálogo. */
public record Libro(int id, String titulo, String autor, String prestatario,
                    LocalDate fechaPrestamo, LocalDate fechaLimite) {

    /** Constructor sin fechas (libros disponibles o cargados de la v1.1). */
    public Libro(int id, String titulo, String autor, String prestatario) {
        this(id, titulo, autor, prestatario, null, null);
    }

    public boolean disponible() {
        return prestatario == null;
    }

    /** Vencido: prestado, con fecha límite, y hoy es posterior a ella. */
    public boolean vencido(LocalDate hoy) {
        return !disponible() && fechaLimite != null && hoy.isAfter(fechaLimite);
    }
}