# Resultados de pruebas v1.1 (persistencia)

Ejecución: `java -cp out PruebasPersistencia` (7 pruebas automáticas).

| Prueba | Esperado | Obtenido | Estado |
|---|---|---|---|
| Sin archivo | `cargar()` devuelve false y el catálogo queda vacío | Devuelve false, catálogo vacío | OK |
| Libro añadido | El libro sigue ahí tras guardar y cargar | Sigue ahí con su título y autor | OK |
| Libro prestado | Conserva el prestatario y el otro libro sigue disponible | Conserva a Ana; el otro, disponible | OK |
| Archivo vacío | Carga sin fallar y el catálogo queda vacío | Catálogo vacío sin error | OK |
| Archivo dañado | Lanza un error claro y no modifica el catálogo | Error "línea con formato incorrecto"; catálogo intacto | OK |
| Siguiente ID | Tras cargar, el siguiente libro recibe el ID 3 | ID 3 | OK |
| Texto con `;` | El título no rompe el archivo | Se guarda como `A,B` | OK |

Resultado final: 7 pruebas pasadas, 0 falladas.

## Prueba manual desde el menú
1. Añadir un libro, prestarlo a Ana y salir con `0`.
2. Volver a abrir el programa: el libro y el préstamo siguen ahí.
3. Escribir `basura` en `data/libros.csv` y abrir: aviso y libros de ejemplo, sin cerrarse.