package co.edu.unal.seii.prestamos.domain;

/**
 * El servicio externo de equipos no respondió como se esperaba (código HTTP
 * inesperado o error de red). Vive en el dominio para que los casos de uso
 * puedan reaccionar sin conocer HTTP.
 */
public class ServicioNoDisponible extends RuntimeException {

    public ServicioNoDisponible(String mensaje) {
        super(mensaje);
    }

    public ServicioNoDisponible(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
