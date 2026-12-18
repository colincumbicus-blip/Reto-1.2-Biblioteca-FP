import biblioteca.Biblioteca;
import biblioteca.Libro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Pruebas de fechas límite y retrasos de la v1.2 (sin librerías externas). */
public class PruebasV12 {
    private static final Path ARCHIVO = Path.of("data", "libros.csv");
    private static int pasadas = 0;
    private static int falladas = 0;

    interface Prueba {
        void ejecutar() throws Exception;
    }

    public static void main(String[] args) throws IOException {
        byte[] copia = Files.exists(ARCHIVO) ? Files.readAllBytes(ARCHIVO) : null;
        try {
            ejecutar("A tiempo", PruebasV12::aTiempo);
            ejecutar("Vencido", PruebasV12::vencido);
            ejecutar("Justo en la fecha límite", PruebasV12::justoEnLaFechaLimite);
            ejecutar("Devuelto", PruebasV12::devuelto);
            ejecutar("Prestar un libro ya prestado", PruebasV12::yaPrestado);
            ejecutar("Libro disponible", PruebasV12::disponible);
            ejecutar("Guardar y cargar fechas", PruebasV12::guardarYCargar);
            ejecutar("Archivo de la v1.1", PruebasV12::archivoV11);
        } finally {
            if (copia == null) Files.deleteIfExists(ARCHIVO);
            else Files.write(ARCHIVO, copia);
        }
        System.out.println();
        System.out.println("Pruebas pasadas: " + pasadas + " | falladas: " + falladas);
        if (falladas > 0) System.exit(1);
    }

    private static void aTiempo() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        LocalDate hoy = LocalDate.now();
        b.prestar(1, "Ana");
        Libro l = b.listar().get(0);
        comprobar("A tiempo: fecha límite = hoy + 14 días y no está vencido",
                hoy.equals(l.fechaPrestamo())
                        && hoy.plusDays(14).equals(l.fechaLimite())
                        && b.vencidos(hoy).isEmpty());
    }

    private static void vencido() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        LocalDate hoy = LocalDate.now();
        b.prestar(1, "Ana");
        Libro l = b.listar().get(0);
        LocalDate dentroDe15 = hoy.plusDays(15);
        comprobar("Vencido: 15 días después aparece en vencidos con 1 día de retraso",
                b.vencidos(dentroDe15).size() == 1
                        && b.vencidos(dentroDe15).get(0).id() == 1
                        && ChronoUnit.DAYS.between(l.fechaLimite(), dentroDe15) == 1);
    }

    private static void justoEnLaFechaLimite() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        LocalDate hoy = LocalDate.now();
        b.prestar(1, "Ana");
        comprobar("Justo en la fecha límite: el último día no está vencido",
                b.vencidos(hoy.plusDays(14)).isEmpty());
    }

    private static void devuelto() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        LocalDate hoy = LocalDate.now();
        b.prestar(1, "Ana");
        b.devolver(1);
        Libro l = b.listar().get(0);
        comprobar("Devuelto: queda disponible, sin fechas y no figura como vencido",
                l.disponible() && l.fechaPrestamo() == null && l.fechaLimite() == null
                        && b.vencidos(hoy.plusDays(30)).isEmpty());
    }

    private static void yaPrestado() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        b.prestar(1, "Ana");
        LocalDate limite = b.listar().get(0).fechaLimite();
        boolean segundo = b.prestar(1, "Luis");
        Libro l = b.listar().get(0);
        comprobar("Prestar un libro ya prestado: se rechaza y no cambia prestatario ni fechas",
                !segundo && "Ana".equals(l.prestatario()) && limite.equals(l.fechaLimite()));
    }

    private static void disponible() {
        Biblioteca b = new Biblioteca();
        b.agregar("Libro", "Autor");
        comprobar("Libro disponible: nunca figura como vencido",
                b.vencidos(LocalDate.now().plusDays(100)).isEmpty());
    }

    private static void guardarYCargar() throws Exception {
        borrar();
        Biblioteca a = new Biblioteca();
        a.agregar("Libro", "Autor");
        a.prestar(1, "Ana");
        Libro original = a.listar().get(0);
        a.guardar();
        Biblioteca b = new Biblioteca();
        b.cargar();
        Libro cargado = b.listar().get(0);
        comprobar("Guardar y cargar: las fechas se conservan",
                original.fechaPrestamo().equals(cargado.fechaPrestamo())
                        && original.fechaLimite().equals(cargado.fechaLimite()));
    }

    private static void archivoV11() throws Exception {
        borrar();
        escribir("1;Libro;Autor;Ana;;\n");
        Biblioteca b = new Biblioteca();
        b.cargar();
        Libro l = b.listar().get(0);
        comprobar("Archivo de la v1.1: libro prestado sin fechas se carga y no es vencido",
                !l.disponible() && l.fechaLimite() == null
                        && b.vencidos(LocalDate.now().plusDays(100)).isEmpty());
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

    private static void escribir(String contenido) throws IOException {
        Files.createDirectories(ARCHIVO.getParent());
        Files.write(ARCHIVO, contenido.getBytes(StandardCharsets.UTF_8));
    }

    private static void borrar() throws IOException {
        Files.deleteIfExists(ARCHIVO);
    }
}
    
