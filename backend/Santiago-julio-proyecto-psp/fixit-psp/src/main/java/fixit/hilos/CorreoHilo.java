package fixit.hilos;

import fixit.model.Incidencia;

/**
 * FORMA 1: extends Thread.
 * Envía (simulado) el correo a los técnicos cuando se declara una incidencia.
 */
public class CorreoHilo extends Thread {

    private final Incidencia incidencia;

    public CorreoHilo(Incidencia incidencia) {
        super("correo-" + incidencia.getId());
        this.incidencia = incidencia;
    }

    @Override
    public void run() {
        try {
            Thread.sleep(300); // simula el servidor de correo -> TIMED_WAITING
            System.out.println("[" + getName() + "] Correo enviado a tecnicos@fixit.test: " + incidencia);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
