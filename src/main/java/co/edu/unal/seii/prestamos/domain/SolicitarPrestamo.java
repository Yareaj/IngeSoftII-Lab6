package co.edu.unal.seii.prestamos.domain;

/**
 * Caso de uso: un estudiante solicita un equipo. Las dependencias llegan por
 * constructor y son contratos del dominio (inversión de dependencias).
 */
public class SolicitarPrestamo {

    private final DisponibilidadEquipos disponibilidad;
    private final PrestamoRepository repositorio;
    private final Notificador notificador;

    public SolicitarPrestamo(DisponibilidadEquipos disponibilidad,
                             PrestamoRepository repositorio,
                             Notificador notificador) {
        this.disponibilidad = disponibilidad;
        this.repositorio = repositorio;
        this.notificador = notificador;
    }

    public Prestamo ejecutar(String estudianteId, int equipoId) {
        if (!disponibilidad.estaDisponible(equipoId)) {
            throw new EquipoNoDisponible(equipoId);
        }
        Prestamo prestamo = new Prestamo(repositorio.siguienteId(), estudianteId, equipoId);
        repositorio.guardar(prestamo);
        notificador.notificar(estudianteId, "Solicitud " + prestamo.getId() + " registrada");
        return prestamo;
    }
}
