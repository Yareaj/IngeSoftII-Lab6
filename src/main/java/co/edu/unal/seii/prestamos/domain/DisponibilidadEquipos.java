package co.edu.unal.seii.prestamos.domain;

/** Puerto de salida: consulta si un equipo puede prestarse. */
public interface DisponibilidadEquipos {

    boolean estaDisponible(int equipoId);
}
