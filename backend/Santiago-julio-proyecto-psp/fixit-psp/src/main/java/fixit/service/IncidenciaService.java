package fixit.service;

import fixit.hilos.CorreoHilo;
import fixit.hilos.InformeTarea;
import fixit.model.Incidencia;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Declarar una incidencia.
 * Todo lo lento (correos e informe) se hace EN SEGUNDO PLANO:
 * el método vuelve enseguida sin esperar.
 */
public class IncidenciaService {

    // RECURSO ATÓMICO: IDs sin repetir aunque dos usuarios declaren a la vez.
    private final AtomicInteger siguienteId = new AtomicInteger(1);

    // Lista segura entre hilos con todas las incidencias declaradas.
    private final List<Incidencia> incidencias = Collections.synchronizedList(new ArrayList<>());

    // Pool de 2 hilos para enviar la confirmación al usuario.
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    /** Devuelve un Future con el resultado de la confirmación al usuario. */
    public Future<String> declarar(String espacio, String descripcion, boolean urgente, String emailUsuario) {
        Incidencia inc = new Incidencia(siguienteId.getAndIncrement(), espacio, descripcion, urgente);
        incidencias.add(inc);
        System.out.println("[" + Thread.currentThread().getName() + "] Incidencia declarada: " + inc);

        // FORMA 1 - extends Thread: correo a los técnicos
        new CorreoHilo(inc).start();

        // FORMA 2 - implements Runnable: actualizar el informe en segundo plano
        new Thread(new InformeTarea(incidencias), "informe-" + inc.getId()).start();

        // FORMA 3 - clase anónima: aviso a dirección si es urgente
        if (urgente) {
            new Thread(new Runnable() {
                @Override
                public void run() {
                    System.out.println("[aviso-direccion] ¡Urgente! Avisando a direccion@fixit.test: " + inc);
                }
            }).start();
        }

        // FORMA 4 - lambda + ExecutorService + Future: confirmación al usuario
        return executor.submit(() -> {
            Thread.sleep(200); // simula el envío
            return "Confirmación enviada a " + emailUsuario + " (incidencia #" + inc.getId() + ")";
        });
    }

    public void cerrar() {
        executor.shutdown(); // termina las tareas pendientes y no acepta nuevas
    }
}
