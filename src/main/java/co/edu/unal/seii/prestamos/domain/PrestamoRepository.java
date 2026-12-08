package co.edu.unal.seii.prestamos.domain;

/** Puerto de salida: persistencia de préstamos. */
public interface PrestamoRepository {

    int siguienteId();

    void guardar(Prestamo prestamo);
}
