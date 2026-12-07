package co.edu.unal.seii.prestamos.domain;

import java.time.LocalDate;

/**
 * Agregado Préstamo: protege las reglas de aprobación, renovación y devolución.
 */
public class Prestamo {

    static final int DIAS_DE_PRESTAMO = 7;
    static final int MAXIMO_RENOVACIONES = 1;

    private final int id;
    private final String estudianteId;
    private final int equipoId;
    private EstadoPrestamo estado;
    private LocalDate fechaLimite;
    private int renovaciones;

    public Prestamo(int id, String estudianteId, int equipoId) {
        this.id = id;
        this.estudianteId = estudianteId;
        this.equipoId = equipoId;
        this.estado = EstadoPrestamo.PENDIENTE;
        this.fechaLimite = null;
        this.renovaciones = 0;
    }

    public void aprobar(LocalDate hoy) {
        if (estado != EstadoPrestamo.PENDIENTE) {
            throw new IllegalStateException("Solo se aprueba un préstamo pendiente");
        }
        estado = EstadoPrestamo.APROBADO;
        fechaLimite = hoy.plusDays(DIAS_DE_PRESTAMO);
    }

    public void renovar() {
        if (estado != EstadoPrestamo.APROBADO) {
            throw new IllegalStateException("Solo se renueva un préstamo aprobado");
        }
        boolean puedeRenovarse = renovaciones < MAXIMO_RENOVACIONES;
        if (!puedeRenovarse) {
            throw new IllegalStateException("El préstamo ya fue renovado");
        }
        fechaLimite = fechaLimite.plusDays(DIAS_DE_PRESTAMO);
        renovaciones++;
    }

    public void devolver() {
        if (estado != EstadoPrestamo.APROBADO) {
            throw new IllegalStateException("Solo se devuelve un préstamo aprobado");
        }
        estado = EstadoPrestamo.DEVUELTO;
    }

    public int getId() {
        return id;
    }

    public String getEstudianteId() {
        return estudianteId;
    }

    public int getEquipoId() {
        return equipoId;
    }

    public EstadoPrestamo getEstado() {
        return estado;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public int getRenovaciones() {
        return renovaciones;
    }
}
