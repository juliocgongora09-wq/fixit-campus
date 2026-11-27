# FixIt Campus – PSP 1.er trimestre

Java 17 o superior. Sin librerías externas.

## Cómo ejecutarlo (IntelliJ)
1. Abre la carpeta del proyecto.
2. Clic derecho en `src/main/java` > *Mark Directory as* > **Sources Root**.
3. Clic derecho en `src/test/java` > *Mark Directory as* > **Test Sources Root**.
4. Ejecuta `App.java` (demo) y `PruebaConcurrencia.java` (pruebas).

## Dónde está cada requisito

| Requisito | Archivo |
|---|---|
| Hilo con `extends Thread` | `hilos/CorreoHilo.java` |
| Hilo con `implements Runnable` | `hilos/InformeTarea.java` |
| Hilo con clase anónima | `service/IncidenciaService.java` (aviso urgente) |
| Hilo con lambda | `service/IncidenciaService.java` (confirmación) y `App.java` |
| Tarea en segundo plano (correos e informe) | `service/IncidenciaService.java` |
| Los 6 estados de un hilo | `App.java`, parte 2 |
| Recurso atómico | `AtomicInteger` (IDs) y `AtomicBoolean` (asignación) |
| ExecutorService + Future | `service/IncidenciaService.java` y `App.java` |
| Condición de carrera (antes/después) | `PruebaConcurrencia.java`, parte 1 |
| Corrupción de memoria | `PruebaConcurrencia.java`, parte 2 |
| Bloqueante / no bloqueante | `synchronized` y `get()` / `compareAndSet()` e `isDone()` |

## Estructura
```
src/main/java/fixit/
├── App.java          programa principal
├── model/            Incidencia
├── hilos/            CorreoHilo, InformeTarea
└── service/          IncidenciaService, AsignacionService
src/test/java/fixit/
└── PruebaConcurrencia.java
```
