package fixit;

import fixit.hilos.CorreoHilo;
import fixit.model.Incidencia;
import fixit.service.AsignacionService;
import fixit.service.IncidenciaService;

import java.util.concurrent.Future;

/** Programa principal: enseña todo lo que pide PSP en el 1.er trimestre. */
public class App {

    public static void main(String[] args) throws Exception {

        // ===== 1. DECLARAR INCIDENCIAS (tareas en segundo plano + Future) =====
        System.out.println("===== 1. DECLARAR INCIDENCIAS =====");
        IncidenciaService incidencias = new IncidenciaService();

        Future<String> f1 = incidencias.declarar("Aula A-101", "El proyector no enciende", false, "ana@fixit.test");
        Future<String> f2 = incidencias.declarar("Aseo B-1", "Fuga de agua", true, "luis@fixit.test");

        // isDone() es NO BLOQUEANTE: pregunta y sigue.
        System.out.println("[main] ¿Confirmación ya enviada? " + f1.isDone() + " -> el main sigue trabajando");

        // get() es BLOQUEANTE: espera hasta tener el resultado.
        System.out.println("[main] " + f1.get());
        System.out.println("[main] " + f2.get());
        incidencias.cerrar();
        Thread.sleep(400); // dejamos que terminen los correos para que la salida quede ordenada

        // ===== 2. ESTADOS DE LOS HILOS (dos técnicos y la misma incidencia) =====
        System.out.println("\n===== 2. ESTADOS DE LOS HILOS =====");
        AsignacionService asignacion = new AsignacionService();
        Incidencia inc = new Incidencia(99, "Taller 2", "Enchufe quemado", true);

        // Técnico Ana coge el cerrojo de la incidencia y tarda en guardar.
        Thread ana = new Thread(() -> {
            System.out.println("[ana] Mi estado mientras trabajo: " + Thread.currentThread().getState()); // RUNNABLE
            synchronized (inc) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                asignacion.asignar(inc, "Ana");
            }
        }, "ana");

        // Técnico Pedro quiere la misma incidencia -> tendrá que esperar al cerrojo.
        Thread pedro = new Thread(() -> asignacion.asignar(inc, "Pedro"), "pedro");

        // Supervisor espera (join) a que Ana termine.
        Thread supervisor = new Thread(() -> {
            try {
                ana.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "supervisor");

        // Correo de aviso de la incidencia.
        Thread correo = new CorreoHilo(inc);

        System.out.println("correo     -> " + correo.getState());      // NEW
        ana.start();
        Thread.sleep(50);
        pedro.start();
        supervisor.start();
        correo.start();
        Thread.sleep(100);
        System.out.println("pedro      -> " + pedro.getState());       // BLOCKED
        System.out.println("supervisor -> " + supervisor.getState());  // WAITING
        System.out.println("correo     -> " + correo.getState());      // TIMED_WAITING

        ana.join();
        pedro.join();
        supervisor.join();
        correo.join();
        System.out.println("pedro      -> " + pedro.getState());       // TERMINATED
        System.out.println("Resultado: la incidencia la tiene " + inc.getTecnico());
    }
}
