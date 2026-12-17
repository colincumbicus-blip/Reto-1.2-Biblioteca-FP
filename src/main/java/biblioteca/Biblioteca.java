package biblioteca;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Lógica de negocio del catálogo y los préstamos. */
public class Biblioteca {
    private static final Path ARCHIVO = Path.of("data", "libros.csv");

    private final Map<Integer, Libro> libros = new LinkedHashMap<>();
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
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), validar(persona)));
        return true;
    }

    public boolean devolver(int id) {
        Libro libro = libros.get(id);
        if (libro == null || libro.disponible()) return false;
        libros.put(id, new Libro(id, libro.titulo(), libro.autor(), null));
        return true;
    }

    public boolean eliminar(int id) {
        Libro libro = libros.get(id);
        if (libro == null || !libro.disponible()) return false;
        libros.remove(id);
        return true;
    }

    /** Guarda el catálogo en data/libros.csv (formato de docs/persistencia.md). */
    public void guardar() throws IOException {
        Files.createDirectories(ARCHIVO.getParent());
        List<String> lineas = new ArrayList<>();
        for (Libro libro : libros.values()) {
            String prestatario = libro.prestatario() == null ? "" : limpiar(libro.prestatario());
            // Los dos últimos campos (fechas) quedan vacíos hasta la v1.2.
            lineas.add(libro.id() + ";" + limpiar(libro.titulo()) + ";"
                    + limpiar(libro.autor()) + ";" + prestatario + ";;");
        }
        Files.write(ARCHIVO, lineas, StandardCharsets.UTF_8);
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
            cargados.put(id, new Libro(id, validar(campos[1]), validar(campos[2]), prestatario));
            maximoId = Math.max(maximoId, id);
        }
        libros.clear();
        libros.putAll(cargados);
        siguienteId = maximoId + 1;
        return true;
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
