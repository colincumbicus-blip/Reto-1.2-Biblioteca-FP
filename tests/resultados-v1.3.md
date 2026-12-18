Ejecución: `java -cp out PruebasV13` (9 pruebas automáticas).

| Prueba | Esperado | Estado |
|---|---|---|
| Prestar y devolver | Aparece un registro con prestatario, título y fechas | OK |
| Prestado sin devolver | Un libro aún prestado no tiene historial | OK |
| Varios préstamos | El historial muestra primero el préstamo más reciente | OK |
| Libros separados | El historial de un libro no se mezcla con el de otro | OK |
| Libro sin historial | La lista está vacía | OK |
| ID inexistente | Lista vacía y sin error | OK |
| Guardar y cargar | El registro se conserva con sus fechas | OK |
| Sin archivo | `cargarHistorial()` devuelve false y no hay historial | OK |
| Archivo dañado | Lanza un error claro y el historial queda vacío | OK |

Resultado final: 9 pruebas pasadas, 0 falladas.

1. Prestar el libro 1 a Ana (opción 3), devolverlo (opción 4) y ver su historial (opción 7): aparece el registro de Ana.
2. Consultar el libro 2, que no tiene historial (opción 7): sale "Este libro no tiene historial."
3. Salir con `0` y volver a abrir: el historial del libro 1 sigue ahí.
4. Escribir `basura` en `data/historial.csv` y abrir: aviso y el menú se abre con el historial vacío.