package co.edu.unal.seii.prestamos.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcula la multa (en pesos) por devolver un equipo después de la fecha límite.
 * Construida con TDD, una regla por ciclo.
 */
public class CalculadoraMulta {

    public int calcular(LocalDate fechaLimite, LocalDate fechaDevolucion, boolean esMonitor) {
        long dias = ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion);
        if (dias <= 0) {
            return 0;
        }
        return (int) (dias * 2000);
    }
}
