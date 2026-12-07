package co.edu.unal.seii.prestamos.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Parte 1: pruebas unitarias del agregado Prestamo (sin red, BD ni framework). */
class PrestamoTest {

    private static final LocalDate HOY = LocalDate.of(2026, 11, 18);

    private Prestamo prestamo;

    @BeforeEach
    void prepararPrestamoPendiente() {
        // Arrange común
        prestamo = new Prestamo(1, "1023", 12);
    }

    @Test
    void aprobar_prestamoPendiente_quedaAprobadoConLimiteEnSieteDias() {
        // Act
        prestamo.aprobar(HOY);

        // Assert
        assertEquals(EstadoPrestamo.APROBADO, prestamo.getEstado());
        assertEquals(LocalDate.of(2026, 11, 25), prestamo.getFechaLimite());
    }

    @Test
    void renovar_porSegundaVez_lanzaError() {
        // Arrange
        prestamo.aprobar(HOY);
        prestamo.renovar();

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> prestamo.renovar());

        // Assert
        assertEquals("El préstamo ya fue renovado", error.getMessage());
    }

    @Test
    void renovar_prestamoAprobado_extiendeLimiteSieteDiasMas() {
        // Arrange
        prestamo.aprobar(HOY);

        // Act
        prestamo.renovar();

        // Assert
        assertEquals(LocalDate.of(2026, 12, 2), prestamo.getFechaLimite());
        assertEquals(1, prestamo.getRenovaciones());
    }

    @Test
    void aprobar_prestamoYaAprobado_lanzaError() {
        // Arrange
        prestamo.aprobar(HOY);

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> prestamo.aprobar(HOY));

        // Assert
        assertEquals("Solo se aprueba un préstamo pendiente", error.getMessage());
    }

    @Test
    void renovar_prestamoPendiente_lanzaErrorSoloSeRenuevaAprobado() {
        // Arrange: el préstamo sigue PENDIENTE

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> prestamo.renovar());

        // Assert
        assertEquals("Solo se renueva un préstamo aprobado", error.getMessage());
    }

    @Test
    void devolver_prestamoAprobado_quedaDevuelto() {
        // Arrange
        prestamo.aprobar(HOY);

        // Act
        prestamo.devolver();

        // Assert
        assertEquals(EstadoPrestamo.DEVUELTO, prestamo.getEstado());
    }

    @Test
    void devolver_prestamoYaDevuelto_lanzaError() {
        // Arrange
        prestamo.aprobar(HOY);
        prestamo.devolver();

        // Act
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> prestamo.devolver());

        // Assert
        assertEquals("Solo se devuelve un préstamo aprobado", error.getMessage());
    }
}
