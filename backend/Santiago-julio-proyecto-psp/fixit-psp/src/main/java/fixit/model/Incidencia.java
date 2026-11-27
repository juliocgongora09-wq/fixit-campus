package fixit.model;

import java.util.concurrent.atomic.AtomicBoolean;

/** Una avería del campus. */
public class Incidencia {

    private final int id;
    private final String espacio;
    private final String descripcion;
    private final boolean urgente;
    private String tecnico; // null = sin asignar

    // RECURSO ATÓMICO: se usa en la asignación sin bloqueo (AsignacionService).
    private final AtomicBoolean asignada = new AtomicBoolean(false);

    public Incidencia(int id, String espacio, String descripcion, boolean urgente) {
        this.id = id;
        this.espacio = espacio;
        this.descripcion = descripcion;
        this.urgente = urgente;
    }

    public int getId() { return id; }
    public String getEspacio() { return espacio; }
    public String getDescripcion() { return descripcion; }
    public boolean isUrgente() { return urgente; }
    public String getTecnico() { return tecnico; }
    public void setTecnico(String tecnico) { this.tecnico = tecnico; }
    public AtomicBoolean getAsignada() { return asignada; }

    @Override
    public String toString() {
        return "#" + id + " " + espacio + " - " + descripcion + (urgente ? " (URGENTE)" : "");
    }
}
