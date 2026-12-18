# Historial de préstamos (v1.3)

## Qué se registra

Cada vez que se devuelve un libro, se añade un registro al historial con estos datos:

- ID del libro.
- Título.
- Prestatario.
- Fecha de préstamo.
- Fecha de devolución.

Solo aparecen los préstamos ya devueltos. Los libros que siguen prestados no figuran hasta que se devuelven.

## Cómo se guarda

Los registros se guardan en `data/historial.csv`, en UTF-8, con un registro por línea y los campos separados por `;`:

    idLibro;titulo;prestatario;fechaPrestamo;fechaDevolucion

Las fechas usan el formato AAAA-MM-DD. Ejemplo de una línea:

    1;Don Quijote de la Mancha;Ana;2027-07-01;2027-07-10

- El historial se guarda junto con el catálogo al salir y se carga al iniciar.
- Si `data/historial.csv` no existe, el historial empieza vacío.
- Si el archivo está dañado, se muestra un aviso y el historial empieza vacío, sin cerrar el programa.
- Como en `libros.csv`, un `;` dentro de un texto se sustituye por `,`.
- La carpeta `data/` está en `.gitignore`, así que el historial no se sube al repositorio.

## Cómo se consulta

Una nueva opción del menú, "Ver historial de préstamos", muestra los registros del más reciente al más antiguo. Si todavía no hay ninguno, muestra "No hay préstamos devueltos."

## Ejemplo de salida por pantalla

    === Historial de préstamos ===
    2 | La metamorfosis | Luis | 2027-07-05 -> 2027-07-08
    1 | Don Quijote de la Mancha | Ana | 2027-07-01 -> 2027-07-10