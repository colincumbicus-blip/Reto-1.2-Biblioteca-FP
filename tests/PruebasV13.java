import biblioteca.Biblioteca;
import biblioteca.Biblioteca.Registro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

/** Pruebas del historial de préstamos de la v1.3 (sin librerías externas). */
public class PruebasV13 {
    private static final Path LIBROS = Path.of("data", "libros.csv");
    private static final Path HISTORIAL = Path.of("data", "historial.csv");
    private static int pasadas = 0;
    private static int falladas = 0;

    interface Prueba {
        void ejecutar() throws Exception;
    }

    public static void main(String[] args) throws IOException {
        byte[] copiaLibros = Files.exists(LIBROS) ? Files.readAllBytes(LIBROS) : null;
        byte[] copiaHistorial = Files.exists(HISTORIAL) ? Files.readAllBytes(HISTORIAL) : null;
        try {
            ejecutar("Prestar y devolver", PruebasV13::prestarYDevolver);
            ejecutar("Prestado sin devolver", PruebasV13::prestadoSinDevolver);
            ejecutar("Varios préstamos", PruebasV13::variosEnOrden);
            ejecutar("Libros separados", PruebasV13::librosSeparados);
            ejecutar("Libro sin historial", PruebasV13::sinHistorial);
            ejecutar("ID inexistente", PruebasV13::idInexistente);
            ejecutar("Guardar y cargar", PruebasV13::guardarYCargar);
            ejecutar("Sin archivo", PruebasV13::sinArchivo);
            ejecutar("Archivo dañado", PruebasV13::archivoDanado);
        } finally {
            restaurar(LIBROS, copiaLibros);
            restaurar(HISTORIAL, copiaHistorial);
        }
        System.out.println();
        System.out.println("Pruebas pasadas: " + pasadas + " | falladas: " + falladas);
        if (falladas > 0) System.exit(1);
    }

    private static Biblioteca crear() {
        Biblioteca b = new Biblioteca();
        b.agregar("Don Quijote", "Cervantes");
        b.agregar("La metamorfosis", "Kafka");
        return b;
    }

    private static void prestarYDevolver() {
        Biblioteca b = crear();
        LocalDate hoy = LocalDate.now();
        b.prestar(1, "Ana");
        boolean devuelto = b.devolver(1);
        List<Registro> r = b.historial(1);
        comprobar("Prestar y devolver: aparece un registro con prestatario y fechas",
                devuelto && r.size() == 1
                        && r.get(0).prestatario().equals("Ana")
                        && r.get(0).titulo().equals("Don Quijote")
                        && r.get(0).fechaPrestamo().equals(hoy)
                        && r.get(0).fechaDevolucion().equals(hoy));
    }

    private static void prestadoSinDevolver() {
        Biblioteca b = crear();
        b.prestar(1, "Ana");
        comprobar("Libro prestado y no devuelto: todavía no tiene historial",
                b.historial(1).isEmpty());
    }

    private static void variosEnOrden() {
        Biblioteca b = crear();
        b.prestar(1, "Ana");
        b.devolver(1);
        b.prestar(1, "Luis");
        b.devolver(1);
        List<Registro> r = b.historial(1);
        comprobar("Varios préstamos del mismo libro: primero el más reciente",
                r.size() == 2
                        && r.get(0).prestatario().equals("Luis")
                        && r.get(1).prestatario().equals("Ana"));
    }

    private static void librosSeparados() {
        Biblioteca b = crear();
        b.prestar(1, "Ana");
        b.devolver(1);
        b.prestar(2, "Luis");
        b.devolver(2);
        List<Registro> r1 = b.historial(1);
        List<Registro> r2 = b.historial(2);
        comprobar("El historial de un libro no se mezcla con el de otro",
                r1.size() == 1 && r1.get(0).prestatario().equals("Ana")
                        && r2.size() == 1 && r2.get(0).prestatario().equals("Luis"));
    }

    private static void sinHistorial() {
        Biblioteca b = crear();
        comprobar("Libro sin historial: la lista está vacía", b.historial(1).isEmpty());
    }

    private static void idInexistente() {
        Biblioteca b = crear();
        comprobar("ID inexistente: lista vacía y sin error", b.historial(99).isEmpty());
    }

    private static void guardarYCargar() throws Exception {
        borrar();
        Biblioteca a = crear();
        a.prestar(1, "Ana");
        a.devolver(1);
        a.guardar();
        Biblioteca b = new Biblioteca();
        b.cargar();
        boolean cargado = b.cargarHistorial();
        List<Registro> r = b.historial(1);
        comprobar("Guardar y cargar: el registro se conserva con sus fechas",
                cargado && r.size() == 1
                        && r.get(0).prestatario().equals("Ana")
                        && r.get(0).fechaDevolucion().equals(LocalDate.now()));
    }

    private static void sinArchivo() throws Exception {
        borrar();
        Biblioteca b = new Biblioteca();
        comprobar("Sin archivo: cargarHistorial() devuelve false y no hay historial",
                !b.cargarHistorial() && b.historial(1).isEmpty());
    }

    private static void archivoDanado() throws Exception {
        borrar();
        escribir(HISTORIAL, "basura");
        Biblioteca b = new Biblioteca();
        boolean lanza = false;
        try {
            b.cargarHistorial();
        } catch (IllegalArgumentException ex) {
            lanza = true;
        }
        comprobar("Archivo dañado: lanza error claro y el historial queda vacío",
                lanza && b.historial(1).isEmpty());
    }

    private static void ejecutar(String nombre, Prueba prueba) {
        try {
            prueba.ejecutar();
        } catch (Exception ex) {
            comprobar(nombre + " (excepción inesperada: " + ex + ")", false);
        }
    }

    private static void comprobar(String descripcion, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[FALLO] ") + descripcion);
        if (ok) pasadas++; else falladas++;
    }

    private static void escribir(Path archivo, String contenido) throws IOException {
        Files.createDirectories(archivo.getParent());
        Files.write(archivo, contenido.getBytes(StandardCharsets.UTF_8));
    }

    private static void borrar() throws IOException {
        Files.deleteIfExists(LIBROS);
        Files.deleteIfExists(HISTORIAL);
    }

    private static void restaurar(Path archivo, byte[] copia) throws IOException {
        if (copia == null) Files.deleteIfExists(archivo);
        else Files.write(archivo, copia);
    }
}

