package co.edu.unal.seii.prestamos.data;

import co.edu.unal.seii.prestamos.domain.EquipoNoDisponible;
import co.edu.unal.seii.prestamos.domain.EstadoPrestamo;
import co.edu.unal.seii.prestamos.domain.Notificador;
import co.edu.unal.seii.prestamos.domain.Prestamo;
import co.edu.unal.seii.prestamos.domain.SolicitarPrestamo;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

/**
 * Parte 4 (d): caso de uso de extremo a extremo con el adaptador HTTP real
 * contra MockWebServer, un fake en memoria y un notificador mock.
 */
class SolicitarPrestamoIntegracionTest {

    private MockWebServer servidor;
    private PrestamoRepositoryEnMemoria repositorio;
    private Notificador notificador;
    private SolicitarPrestamo casoDeUso;

    @BeforeEach
    void prepararCasoDeUso() throws IOException {
        servidor = new MockWebServer();
        servidor.start();
        repositorio = new PrestamoRepositoryEnMemoria();
        notificador = mock(Notificador.class);
        DisponibilidadEquiposHttp disponibilidad = new DisponibilidadEquiposHttp(servidor.url("/").toString());
        casoDeUso = new SolicitarPrestamo(disponibilidad, repositorio, notificador);
    }

    @AfterEach
    void detenerServidor() throws IOException {
        servidor.shutdown();
    }

    @Test
    void ejecutar_equipoDisponibleEnLaApi_quedaGuardadoEnElRepositorio() {
        // Arrange
        servidor.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"id\": 12, \"nombre\": \"Portatil\", \"estado\": \"disponible\"}"));

        // Act
        Prestamo p = casoDeUso.ejecutar("1023", 12);

        // Assert
        assertEquals(1, repositorio.todos().size());
        Prestamo guardado = repositorio.todos().get(0);
        assertEquals(p, guardado);
        assertEquals(1, guardado.getId());
        assertEquals("1023", guardado.getEstudianteId());
        assertEquals(12, guardado.getEquipoId());
        assertEquals(EstadoPrestamo.PENDIENTE, guardado.getEstado());
        verify(notificador).notificar("1023", "Solicitud 1 registrada");
    }

    @Test
    void ejecutar_equipoPrestadoEnLaApi_noGuardaNada() {
        // Arrange
        servidor.enqueue(new MockResponse()
                .setResponseCode(200)
                .addHeader("Content-Type", "application/json")
                .setBody("{\"id\": 12, \"nombre\": \"Portatil\", \"estado\": \"prestado\"}"));

        // Act
        assertThrows(EquipoNoDisponible.class, () -> casoDeUso.ejecutar("1023", 12));

        // Assert
        assertTrue(repositorio.todos().isEmpty());
        verifyNoInteractions(notificador);
    }
}
