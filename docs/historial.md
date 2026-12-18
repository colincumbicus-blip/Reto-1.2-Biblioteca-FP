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

La opción 7 del menú, "Ver historial de un libro", pide el ID del libro y muestra sus préstamos ya devueltos, del más reciente al más antiguo. Si el libro no tiene historial, muestra "Este libro no tiene historial."

## Ejemplo de salida por pantalla

    Opción: 7
    ID: 1
    Historial del libro 1 (Don Quijote de la Mancha):
    Luis | 2027-07-12 -> 2027-07-20
    Ana | 2027-07-01 -> 2027-07-10