package co.edu.unal.seii.prestamos.domain;

/** Puerto de salida: avisa al estudiante. */
public interface Notificador {

    void notificar(String estudianteId, String mensaje);
}
