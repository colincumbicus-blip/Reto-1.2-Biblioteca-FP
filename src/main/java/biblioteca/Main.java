package biblioteca;

import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Scanner;

/** Interfaz de consola. */
public class Main {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();
        try {
            if (!biblioteca.cargar()) cargarEjemplos(biblioteca);
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Aviso: no se pudo leer data/libros.csv (" + ex.getMessage()
                    + "). Se usa el catálogo de ejemplo.");
            cargarEjemplos(biblioteca);
        }
        try {
            biblioteca.cargarHistorial();
        } catch (IOException | IllegalArgumentException ex) {
            System.out.println("Aviso: no se pudo leer data/historial.csv (" + ex.getMessage()
                    + "). El historial empieza vacío.");
        }
        try (Scanner entrada = new Scanner(System.in)) {
            while (true) {
                System.out.println("\n=== Biblioteca-FP v1.3 ===");
                System.out.println("1. Listar libros\n2. Añadir libro\n3. Prestar libro\n4. Devolver libro\n5. Eliminar libro\n6. Listar préstamos vencidos\n7. Ver historial de un libro\n0. Salir");
                System.out.print("Opción: ");
                if (!entrada.hasNextLine()) return;
                String opcion = entrada.nextLine().strip();
                try {
                    switch (opcion) {
                        case "1" -> {
                            if (biblioteca.listar().isEmpty()) System.out.println("Catálogo vacío.");
                            for (Libro libro : biblioteca.listar()) {
                                String estado = "Disponible";
                                if (!libro.disponible()) {
                                    estado = "Prestado a " + libro.prestatario();
                                    if (libro.fechaLimite() != null) estado += " (hasta " + libro.fechaLimite() + ")";
                                }
                                System.out.printf("%d | %s | %s | %s%n", libro.id(), libro.titulo(), libro.autor(), estado);
                            }
                        }
                        case "2" -> {
                            String titulo = leer(entrada, "Título: ");
                            String autor = leer(entrada, "Autor: ");
                            Libro libro = biblioteca.agregar(titulo, autor);
                            System.out.println("Libro añadido. ID: " + libro.id());
                        }
                        case "3" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            String persona = leer(entrada, "Nombre del prestatario: ");
                            if (biblioteca.prestar(id, persona)) {
                                Libro prestado = biblioteca.listar().stream()
                                        .filter(l -> l.id() == id).findFirst().orElseThrow();
                                System.out.println("Préstamo registrado. Fecha límite: " + prestado.fechaLimite());
                            } else {
                                System.out.println("Libro inexistente o no disponible.");
                            }
                        }
                        case "4" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            System.out.println(biblioteca.devolver(id) ? "Devolución registrada." : "Libro inexistente o no prestado.");
                        }
                        case "5" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            System.out.println(biblioteca.eliminar(id) ? "Libro eliminado." : "Libro inexistente o prestado.");
                        }
                        case "6" -> {
                            var vencidos = biblioteca.vencidos();
                            if (vencidos.isEmpty()) System.out.println("No hay préstamos vencidos.");
                            for (Libro libro : vencidos) {
                                long retraso = ChronoUnit.DAYS.between(libro.fechaLimite(), LocalDate.now());
                                System.out.printf("%d | %s | %s | límite %s | %d días de retraso%n",
                                        libro.id(), libro.titulo(), libro.prestatario(), libro.fechaLimite(), retraso);
                            }
                        }
                        case "7" -> {
                            int id = Integer.parseInt(leer(entrada, "ID: "));
                            var registros = biblioteca.historial(id);
                            if (registros.isEmpty()) {
                                System.out.println("Este libro no tiene historial.");
                            } else {
                                System.out.println("Historial del libro " + id + " (" + registros.get(0).titulo() + "):");
                                for (Biblioteca.Registro registro : registros) {
                                    String prestamo = registro.fechaPrestamo() == null
                                            ? "sin fecha" : registro.fechaPrestamo().toString();
                                    System.out.printf("%s | %s -> %s%n",
                                            registro.prestatario(), prestamo, registro.fechaDevolucion());
                                }
                            }
                        }
                        case "0" -> { guardar(biblioteca); System.out.println("Hasta pronto."); return; }
                        default -> System.out.println("Opción no válida.");
                    }
                } catch (IllegalArgumentException ex) {
                    System.out.println("Entrada no válida: " + ex.getMessage());
                } catch (java.util.NoSuchElementException ex) {
                    return;
                }
            }
        }
    }

    private static String leer(Scanner entrada, String mensaje) {
        System.out.print(mensaje);
        return entrada.nextLine();
    }

    private static void cargarEjemplos(Biblioteca biblioteca) {
        biblioteca.agregar("Don Quijote de la Mancha", "Miguel de Cervantes");
        biblioteca.agregar("La metamorfosis", "Franz Kafka");
    }

    private static void guardar(Biblioteca biblioteca) {
        try {
            biblioteca.guardar();
        } catch (IOException ex) {
            System.out.println("No se pudieron guardar los datos: " + ex.getMessage());
        }
    }
}