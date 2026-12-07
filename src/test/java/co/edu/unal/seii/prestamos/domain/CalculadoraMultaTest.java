package co.edu.unal.seii.prestamos.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Parte 2: pruebas escritas antes del código (TDD), una regla por ciclo. */
class CalculadoraMultaTest {

    private static final LocalDate LIMITE = LocalDate.of(2026, 11, 25);

    private CalculadoraMulta calculadora;

    @BeforeEach
    void prepararCalculadora() {
        calculadora = new CalculadoraMulta();
    }

    // ---- Ciclo 1: devuelto el día límite o antes -> $0 ----

    @Test
    void calcular_devueltoAntesDelLimite_noHayMulta() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.minusDays(1), false);

        // Assert
        assertEquals(0, multa);
    }

    @Test
    void calcular_devueltoExactamenteElDiaLimite_noHayMulta() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE, false);

        // Assert
        assertEquals(0, multa);
    }

    // ---- Ciclo 2: cada día de retraso cuesta $2.000 ----

    @Test
    void calcular_unDiaDeRetraso_cobraDosMil() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.plusDays(1), false);

        // Assert
        assertEquals(2_000, multa);
    }

    // ---- Ciclo 3: tope de $50.000 ----

    @Test
    void calcular_veinticincoDiasDeRetraso_cobraJustoElTope() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.plusDays(25), false);

        // Assert
        assertEquals(50_000, multa);
    }

    @Test
    void calcular_cuarentaDiasDeRetraso_noSuperaElTope() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.plusDays(40), false);

        // Assert
        assertEquals(50_000, multa);
    }

    // ---- Ciclo 4: los monitores pagan la mitad (después del tope) ----

    @Test
    void calcular_monitorConTresDiasDeRetraso_pagaLaMitad() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.plusDays(3), true);

        // Assert
        assertEquals(3_000, multa);
    }

    @Test
    void calcular_monitorConCuarentaDiasDeRetraso_pagaLaMitadDelTope() {
        // Act
        int multa = calculadora.calcular(LIMITE, LIMITE.plusDays(40), true);

        // Assert
        assertEquals(25_000, multa);
    }
}
