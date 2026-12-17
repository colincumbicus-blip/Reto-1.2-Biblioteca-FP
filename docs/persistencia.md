# Persistencia del catálogo (v1.1)

## Problema
En la v1.0 los datos solo existían en memoria y se perdían al cerrar el programa.

## Formato elegido: CSV con separador `;`
Se elige CSV porque es texto plano, fácil de leer y de depurar, y no necesita librerías externas.
El separador es `;` porque los títulos pueden contener comas. Si un texto contiene `;`, se sustituye por `,` al guardarlo.

## Archivo
- Ruta: `data/libros.csv` (la carpeta `data/` se crea sola y está en `.gitignore`).
- Una línea por libro.

## Campos de cada línea
`id;titulo;autor;prestatario;fechaPrestamo;fechaLimite`

Ejemplo:

    1;Don Quijote de la Mancha;Miguel de Cervantes;;;
    2;La metamorfosis;Franz Kafka;Ana;2027-03-01;2027-03-15

Si el libro está disponible, los tres últimos campos van vacíos.

## Comportamiento
- Al elegir **Salir** se guarda el catálogo.
- Al arrancar se carga el archivo.
- Si el archivo no existe, se cargan los dos libros de ejemplo.
- Si el archivo está dañado, se muestra un aviso y se cargan los libros de ejemplo.