package co.edu.unal.seii.prestamos.domain;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Calcula la multa (en pesos) por devolver un equipo después de la fecha límite.
 * Construida con TDD, una regla por ciclo.
 */
public class CalculadoraMulta {

    static final int MULTA_POR_DIA = 2_000;
    static final int MULTA_MAXIMA = 60_000;
    static final int DIVISOR_MONITOR = 2;

    public int calcular(LocalDate fechaLimite, LocalDate fechaDevolucion, boolean esMonitor) {
        long diasDeRetraso = ChronoUnit.DAYS.between(fechaLimite, fechaDevolucion);
        if (diasDeRetraso <= 0) {
            return 0;
        }
        int multa = (int) Math.min(diasDeRetraso * MULTA_POR_DIA, MULTA_MAXIMA);
        return esMonitor ? multa / DIVISOR_MONITOR : multa;
    }
}
