package biblioteca;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lógica de negocio del catálogo y los préstamos. */
public class Biblioteca {
    private static final Path ARCHIVO = Path.of("data", "libros.csv");
    private static final Path ARCHIVO_HISTORIAL = Path.of("data", "historial.csv");
    /** Duración del préstamo en días (ver docs/fechas-limite.md). */
    public static final int DIAS_PRESTAMO = 14;

    /** Préstamo ya devuelto (ver docs/historial.md). */
    public record Registro(int idLibro, String titulo, String prestatario,
                           LocalDate fechaPrestamo, LocalDate fechaDevolucion) {
    }

    private final Map<Integer, Libro> libros = new LinkedHashMap<>();
    private final List<Registro> historial = new ArrayList<>();
    private int siguienteId = 1;

    public Libro agregar(String titulo, String autor) {
        Libro libro = new Libro(siguienteId, validar(titulo), validar(autor), null);
        libros.put(siguienteId++, libro);
        return libro;
    }

    public List<Libro> listar() {
        return new ArrayList<>(libros.values());
    }

    public boolean prestar(int id, String persona) {
        Libro libro = libros.get(id);
        if (libro == null || !libro.disponible()) return false;
        LocalDate hoy = LocalDate.now();
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), validar(persona),
                hoy, hoy.plusDays(DIAS_PRESTAMO)));
        return true;
    }

    public boolean devolver(int id) {
        Libro libro = libros.get(id);
        if (libro == null || libro.disponible()) return false;
        historial.add(new Registro(id, libro.titulo(), libro.prestatario(),
                libro.fechaPrestamo(), LocalDate.now()));
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), null));
        return true;
    }

    public boolean eliminar(int id) {
        Libro libro = libros.get(id);
        if (libro == null || !libro.disponible()) return false;
        libros.remove(id);
        return true;
    }

    /** Historial de un libro, del préstamo devuelto más reciente al más antiguo. */
    public List<Registro> historial(int id) {
        List<Registro> resultado = new ArrayList<>();
        for (int i = historial.size() - 1; i >= 0; i--) {
            if (historial.get(i).idLibro() == id) resultado.add(historial.get(i));
        }
        return resultado;
    }

    /** Libros prestados cuya fecha límite ya pasó. */
    public List<Libro> vencidos() {
        return vencidos(LocalDate.now());
    }

    public List<Libro> vencidos(LocalDate hoy) {
        List<Libro> resultado = new ArrayList<>();
        for (Libro libro : libros.values()) {
            if (libro.vencido(hoy)) resultado.add(libro);
        }
        return resultado;
    }

    /** Guarda el catálogo en data/libros.csv y el historial en data/historial.csv. */
    public void guardar() throws IOException {
        Files.createDirectories(ARCHIVO.getParent());
        List<String> lineas = new ArrayList<>();
        for (Libro libro : libros.values()) {
            String prestatario = libro.prestatario() == null ? "" : limpiar(libro.prestatario());
            String prestamo = libro.fechaPrestamo() == null ? "" : libro.fechaPrestamo().toString();
            String limite = libro.fechaLimite() == null ? "" : libro.fechaLimite().toString();
            lineas.add(libro.id() + ";" + limpiar(libro.titulo()) + ";"
                    + limpiar(libro.autor()) + ";" + prestatario + ";" + prestamo + ";" + limite);
        }
        Files.write(ARCHIVO, lineas, StandardCharsets.UTF_8);
        guardarHistorial();
    }

    /** Guarda el historial en data/historial.csv (formato de docs/historial.md). */
    public void guardarHistorial() throws IOException {
        Files.createDirectories(ARCHIVO_HISTORIAL.getParent());
        List<String> lineas = new ArrayList<>();
        for (Registro registro : historial) {
            String prestamo = registro.fechaPrestamo() == null ? "" : registro.fechaPrestamo().toString();
            lineas.add(registro.idLibro() + ";" + limpiar(registro.titulo()) + ";"
                    + limpiar(registro.prestatario()) + ";" + prestamo + ";"
                    + registro.fechaDevolucion());
        }
        Files.write(ARCHIVO_HISTORIAL, lineas, StandardCharsets.UTF_8);
    }

    /**
     * Carga el catálogo desde data/libros.csv.
     * Devuelve false si el archivo no existe. Si está dañado lanza una excepción
     * y el catálogo actual no se modifica.
     */
    public boolean cargar() throws IOException {
        if (!Files.exists(ARCHIVO)) return false;
        Map<Integer, Libro> cargados = new LinkedHashMap<>();
        int maximoId = 0;
        for (String linea : Files.readAllLines(ARCHIVO, StandardCharsets.UTF_8)) {
            if (linea.isBlank()) continue;
            String[] campos = linea.split(";", -1);
            if (campos.length != 6) {
                throw new IllegalArgumentException("línea con formato incorrecto: " + linea);
            }
            int id = Integer.parseInt(campos[0].strip());
            if (cargados.containsKey(id)) {
                throw new IllegalArgumentException("ID repetido: " + id);
            }
            String prestatario = campos[3].isBlank() ? null : validar(campos[3]);
            LocalDate prestamo = leerFecha(campos[4]);
            LocalDate limite = leerFecha(campos[5]);
            cargados.put(id, new Libro(id, validar(campos[1]), validar(campos[2]),
                    prestatario, prestamo, limite));
            maximoId = Math.max(maximoId, id);
        }
        libros.clear();
        libros.putAll(cargados);
        siguienteId = maximoId + 1;
        return true;
    }

    /**
     * Carga el historial desde data/historial.csv.
     * Devuelve false si el archivo no existe. Si está dañado lanza una excepción
     * y el historial actual no se modifica.
     */
    public boolean cargarHistorial() throws IOException {
        if (!Files.exists(ARCHIVO_HISTORIAL)) return false;
        List<Registro> cargados = new ArrayList<>();
        for (String linea : Files.readAllLines(ARCHIVO_HISTORIAL, StandardCharsets.UTF_8)) {
            if (linea.isBlank()) continue;
            String[] campos = linea.split(";", -1);
            if (campos.length != 5) {
                throw new IllegalArgumentException("línea con formato incorrecto: " + linea);
            }
            LocalDate devolucion = leerFecha(campos[4]);
            if (devolucion == null) {
                throw new IllegalArgumentException("falta la fecha de devolución: " + linea);
            }
            cargados.add(new Registro(Integer.parseInt(campos[0].strip()), validar(campos[1]),
                    validar(campos[2]), leerFecha(campos[3]), devolucion));
        }
        historial.clear();
        historial.addAll(cargados);
        return true;
    }

    private static LocalDate leerFecha(String texto) {
        if (texto.isBlank()) return null;
        try {
            return LocalDate.parse(texto.strip());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("fecha incorrecta: " + texto);
        }
    }

    private static String limpiar(String texto) {
        return texto.replace(';', ',').replace('\n', ' ').replace('\r', ' ');
    }

    private static String validar(String texto) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("El texto no puede estar vacío.");
        }
        return texto.strip();
    }
}