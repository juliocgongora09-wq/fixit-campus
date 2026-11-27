package fixit.service;

import fixit.model.Incidencia;

/**
 * Un técnico se asigna una incidencia.
 * Problema: si dos técnicos lo hacen a la vez, los dos podrían quedársela
 * (CONDICIÓN DE CARRERA). Aquí hay tres versiones.
 */
public class AsignacionService {

    /** MAL: comprobar y asignar son dos pasos; entre medias se cuela el otro hilo. */
    public boolean asignarSinProteccion(Incidencia inc, String tecnico) {
        if (inc.getTecnico() == null) {
            esperar(10); // simula guardar en la base de datos
            inc.setTecnico(tecnico);
            return true;
        }
        return false;
    }

    /** BIEN (BLOQUEANTE): solo un hilo entra; el otro se queda BLOCKED esperando. */
    public boolean asignar(Incidencia inc, String tecnico) {
        synchronized (inc) {
            if (inc.getTecnico() == null) {
                esperar(10);
                inc.setTecnico(tecnico);
                return true;
            }
            return false;
        }
    }

    /**
     * BIEN (NO BLOQUEANTE): compareAndSet cambia false -> true en un solo paso.
     * El que llega tarde no espera: recibe false al momento.
     */
    public boolean asignarAtomico(Incidencia inc, String tecnico) {
        if (inc.getAsignada().compareAndSet(false, true)) {
            inc.setTecnico(tecnico);
            return true;
        }
        return false;
    }

    private void esperar(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
