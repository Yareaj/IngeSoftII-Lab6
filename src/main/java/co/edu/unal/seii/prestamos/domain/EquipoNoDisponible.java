package co.edu.unal.seii.prestamos.domain;

/** El equipo solicitado no se puede prestar en este momento. */
public class EquipoNoDisponible extends RuntimeException {

    public EquipoNoDisponible(int equipoId) {
        super("Equipo " + equipoId + " no disponible");
    }
}
