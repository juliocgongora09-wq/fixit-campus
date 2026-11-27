package fixit;

import fixit.model.Incidencia;
import fixit.service.AsignacionService;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;

/**
 * Pruebas de concurrencia (antes y después de la protección).
 *  1. CONDICIÓN DE CARRERA: dos técnicos y la misma incidencia.
 *  2. CORRUPCIÓN DE MEMORIA: un contador que pierde sumas.
 */
public class PruebaConcurrencia {

    public static void main(String[] args) throws InterruptedException {
        AsignacionService servicio = new AsignacionService();

        System.out.println("===== 1. CONDICIÓN DE CARRERA (100 intentos) =====");
        System.out.println("Sin protección   -> dobles asignaciones: " + probar(servicio::asignarSinProteccion));
        System.out.println("Con synchronized -> dobles asignaciones: " + probar(servicio::asignar));
        System.out.println("Con atómico      -> dobles asignaciones: " + probar(servicio::asignarAtomico));

        System.out.println("\n===== 2. CORRUPCIÓN DE MEMORIA =====");
        corrupcionDeMemoria();
    }

    /** Repite 100 veces: dos técnicos a la vez. Cuenta cuántas veces ganan los dos. */
    private static int probar(BiPredicate<Incidencia, String> asignar) throws InterruptedException {
        int dobles = 0;
        for (int i = 0; i < 100; i++) {
            Incidencia inc = new Incidencia(i, "Aula A-101", "Proyector", false);
            AtomicInteger ganadores = new AtomicInteger();

            Thread t1 = new Thread(() -> { if (asignar.test(inc, "Ana")) ganadores.incrementAndGet(); });
            Thread t2 = new Thread(() -> { if (asignar.test(inc, "Pedro")) ganadores.incrementAndGet(); });
            t1.start();
            t2.start();
            t1.join();
            t2.join();

            if (ganadores.get() > 1) dobles++;
        }
        return dobles;
    }

    // Contador de incidencias registradas: uno normal y uno atómico.
    private static int contadorNormal = 0;
    private static final AtomicInteger contadorAtomico = new AtomicInteger();

    /**
     * 4 hilos registran 100.000 incidencias cada uno (400.000 en total).
     * contadorNormal++ son 3 pasos (leer, sumar, guardar): los hilos se pisan
     * y se pierden sumas. El AtomicInteger lo hace en un solo paso.
     */
    private static void corrupcionDeMemoria() throws InterruptedException {
        Thread[] hilos = new Thread[4];
        for (int i = 0; i < hilos.length; i++) {
            hilos[i] = new Thread(() -> {
                for (int j = 0; j < 100_000; j++) {
                    contadorNormal++;
                    contadorAtomico.incrementAndGet();
                }
            });
            hilos[i].start();
        }
        for (Thread h : hilos) h.join();

        System.out.println("Esperado:            400000");
        System.out.println("Con int normal:      " + contadorNormal + "  <- se han perdido sumas");
        System.out.println("Con AtomicInteger:   " + contadorAtomico.get());
    }
}
