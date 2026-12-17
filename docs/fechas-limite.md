# Diseño: fechas límite de devolución (v1.2)

## Objetivo
Que cada préstamo tenga una fecha límite de devolución y que el programa sepa qué préstamos están vencidos.

## Plazo de préstamo
- Al prestar un libro, la **fecha de préstamo** es la fecha actual (`LocalDate.now()`).
- La **fecha límite** es la fecha de préstamo + **14 días**.
- Al devolver el libro, se borran ambas fechas.

## Regla de "vencido"
Un préstamo está **vencido** cuando el libro sigue prestado y la fecha de hoy es **posterior** a la fecha límite.
- Si hoy es igual a la fecha límite, **no** está vencido (es el último día).
- Días de retraso = días entre la fecha límite y hoy.

## Datos nuevos de cada préstamo
| Dato | Tipo | Ejemplo |
|---|---|---|
| Fecha de préstamo | `LocalDate` | 2026-12-17 |
| Fecha límite | `LocalDate` | 2026-12-31 |

Un libro disponible no tiene ninguna de las dos fechas.

## Cambios en el menú
- Al prestar un libro, el programa muestra la fecha límite de devolución.
- En el listado, un libro prestado muestra su fecha límite.
- Nueva opción: **Listar préstamos vencidos**, con título, prestatario, fecha límite y días de retraso.

## Guardado en el archivo
`data/libros.csv` añade dos columnas al final: `fechaPrestamo` y `fechaLimite`, en formato `AAAA-MM-DD`. En un libro disponible quedan vacías.

Compatibilidad: un archivo de la v1.1 (sin las dos columnas) debe seguir cargándose; esos libros prestados se cargan sin fechas.

## Archivos afectados
- `src/main/java/biblioteca/Libro.java`: nuevos campos de fecha.
- `src/main/java/biblioteca/Biblioteca.java`: calcular la fecha límite, listar vencidos, guardar y cargar las fechas.
- `src/main/java/biblioteca/Main.java`: menú y mensajes.
- `docs/persistencia.md`: actualizar el formato del archivo.