import biblioteca.Biblioteca;
import biblioteca.Libro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Pruebas de persistencia de la v1.1 (sin librerías externas). */
public class PruebasPersistencia {
    private static final Path ARCHIVO = Path.of("data", "libros.csv");
    private static int pasadas = 0;
    private static int falladas = 0;

    interface Prueba {
        void ejecutar() throws Exception;
    }

    public static void main(String[] args) throws IOException {
        byte[] copia = Files.exists(ARCHIVO) ? Files.readAllBytes(ARCHIVO) : null;
        try {
            ejecutar("Sin archivo", PruebasPersistencia::sinArchivo);
            ejecutar("Libro añadido", PruebasPersistencia::libroAnadido);
            ejecutar("Libro prestado", PruebasPersistencia::libroPrestado);
            ejecutar("Archivo vacío", PruebasPersistencia::archivoVacio);
            ejecutar("Archivo dañado", PruebasPersistencia::archivoDanado);
            ejecutar("Siguiente ID", PruebasPersistencia::siguienteId);
            ejecutar("Texto con punto y coma", PruebasPersistencia::puntoYComa);
        } finally {
            if (copia == null) Files.deleteIfExists(ARCHIVO);
            else Files.write(ARCHIVO, copia);
        }
        System.out.println();
        System.out.println("Pruebas pasadas: " + pasadas + " | falladas: " + falladas);
        if (falladas > 0) System.exit(1);
    }

    private static void sinArchivo() throws Exception {
        borrar();
        Biblioteca b = new Biblioteca();
        comprobar("Sin archivo: cargar() devuelve false y el catálogo queda vacío",
                !b.cargar() && b.listar().isEmpty());
    }

    private static void libroAnadido() throws Exception {
        borrar();
        Biblioteca a = new Biblioteca();
        a.agregar("Libro nuevo", "Autor X");
        a.guardar();
        Biblioteca b = new Biblioteca();
        boolean cargado = b.cargar();
        List<Libro> libros = b.listar();
        comprobar("Un libro añadido sigue ahí tras guardar y cargar",
                cargado && libros.size() == 1
                        && libros.get(0).titulo().equals("Libro nuevo")
                        && libros.get(0).autor().equals("Autor X"));
    }

    private static void libroPrestado() throws Exception {
        borrar();
        Biblioteca a = new Biblioteca();
        a.agregar("Don Quijote", "Cervantes");
        a.agregar("La metamorfosis", "Kafka");
        a.prestar(1, "Ana");
        a.guardar();
        Biblioteca b = new Biblioteca();
        b.cargar();
        List<Libro> libros = b.listar();
        comprobar("Un libro prestado conserva su prestatario y el otro sigue disponible",
                libros.size() == 2 && "Ana".equals(libros.get(0).prestatario())
                        && libros.get(1).disponible());
    }

    private static void archivoVacio() throws Exception {
        borrar();
        escribir("");
        Biblioteca b = new Biblioteca();
        boolean cargado = b.cargar();
        comprobar("Archivo vacío: carga sin fallar y el catálogo queda vacío",
                cargado && b.listar().isEmpty());
    }

    private static void archivoDanado() throws Exception {
        borrar();
        escribir("basura");
        Biblioteca b = new Biblioteca();
        boolean lanza = false;
        try {
            b.cargar();
        } catch (IllegalArgumentException ex) {
            lanza = true;
        }
        comprobar("Archivo dañado: lanza error claro y no modifica el catálogo",
                lanza && b.listar().isEmpty());
    }

    private static void siguienteId() throws Exception {
        borrar();
        Biblioteca a = new Biblioteca();
        a.agregar("Uno", "Autor");
        a.agregar("Dos", "Autor");
        a.guardar();
        Biblioteca b = new Biblioteca();
        b.cargar();
        Libro nuevo = b.agregar("Tres", "Autor");
        comprobar("Tras cargar, el siguiente libro recibe el ID 3", nuevo.id() == 3);
    }

    private static void puntoYComa() throws Exception {
        borrar();
        Biblioteca a = new Biblioteca();
        a.agregar("A;B", "C");
        a.guardar();
        Biblioteca b = new Biblioteca();
        b.cargar();
        comprobar("Un título con punto y coma no rompe el archivo",
                b.listar().size() == 1 && b.listar().get(0).titulo().equals("A,B"));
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

