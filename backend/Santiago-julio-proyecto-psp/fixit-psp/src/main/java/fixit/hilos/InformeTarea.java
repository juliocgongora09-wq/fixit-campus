package fixit.hilos;

import fixit.model.Incidencia;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * FORMA 2: implements Runnable.
 * Genera en segundo plano el informe de incidencias abiertas
 * en el fichero informe_incidencias.txt.
 */
public class InformeTarea implements Runnable {

    private final List<Incidencia> incidencias;

    public InformeTarea(List<Incidencia> incidencias) {
        this.incidencias = incidencias;
    }

    @Override
    public void run() {
        // synchronized: dos hilos no pueden escribir el informe a la vez
        // (si no, el fichero podría quedar mezclado).
        synchronized (InformeTarea.class) {
            // Copiamos la lista AHORA, así el informe siempre sale con los datos más nuevos.
            List<Incidencia> copia;
            synchronized (incidencias) {
                copia = new ArrayList<>(incidencias);
            }
            try (FileWriter fw = new FileWriter("informe_incidencias.txt")) {
                fw.write("INFORME DE INCIDENCIAS ABIERTAS - " + LocalDateTime.now() + System.lineSeparator());
                int urgentes = 0;
                for (Incidencia inc : copia) {
                    fw.write(inc + System.lineSeparator());
                    if (inc.isUrgente()) urgentes++;
                }
                fw.write("Total: " + copia.size() + " | Urgentes: " + urgentes + System.lineSeparator());
                System.out.println("[" + Thread.currentThread().getName() + "] Informe generado con "
                        + copia.size() + " incidencias");
            } catch (IOException e) {
                System.out.println("Error generando el informe: " + e.getMessage());
            }
        }
    }
}
