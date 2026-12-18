# Resultados de pruebas v1.2 (fechas límite)

Ejecución: `java -cp out PruebasV12` (8 pruebas automáticas).

| Prueba | Esperado | Estado |
|---|---|---|
| A tiempo | La fecha límite es hoy + 14 días y el libro no está vencido | OK |
| Vencido | 15 días después aparece en vencidos con 1 día de retraso | OK |
| Justo en la fecha límite | El último día no está vencido | OK |
| Devuelto | Queda disponible, sin fechas y no figura como vencido | OK |
| Prestar un libro ya prestado | Se rechaza y no cambia prestatario ni fechas | OK |
| Libro disponible | Nunca figura como vencido | OK |
| Guardar y cargar | Las fechas se conservan | OK |
| Archivo de la v1.1 | Un libro prestado sin fechas se carga y no es vencido | OK |

Resultado final: 8 pruebas pasadas, 0 falladas.