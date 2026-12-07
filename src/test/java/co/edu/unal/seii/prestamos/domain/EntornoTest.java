package co.edu.unal.seii.prestamos.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Prueba trivial pa ver que funciona (AAA)
class EntornoTest {

    @Test
    void suma_unoMasUno_esDos() {
        // Arrange
        int a = 1;
        int b = 1;

        // Act
        int resultado = a + b;

        // Assert
        assertEquals(2, resultado);
    }
}
