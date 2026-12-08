package co.edu.unal.seii.prestamos.data;

import co.edu.unal.seii.prestamos.domain.ServicioNoDisponible;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Parte 4: integración real de HttpClient + Gson + adaptador contra un
 * servidor HTTP local (OkHttp MockWebServer). Nada del adaptador se simula.
 */
class DisponibilidadEquiposHttpTest {

    private MockWebServer servidor;
    private DisponibilidadEquiposHttp adaptador;

    @BeforeEach
    void iniciarServidor() throws IOException {
        servidor = new MockWebServer();
        servidor.start();
        adaptador = new DisponibilidadEquiposHttp(servidor.url("/").toString());
    }

    @AfterEach
    void detenerServidor() throws IOException {
        servidor.shutdown();
    }

    private void responder(int codigo, String cuerpo) {
        servidor.enqueue(new MockResponse()
                .setResponseCode(codigo)
                .addHeader("Content-Type", "application/json")
                .setBody(cuerpo));
    }

    @Test
    void estaDisponible_equipoDisponible_devuelveVerdaderoYLlamaLaRutaCorrecta() throws InterruptedException {
        // Arrange
        responder(200, "{\"id\": 12, \"nombre\": \"Portatil\", \"estado\": \"disponible\"}");

        // Act
        boolean disponible = adaptador.estaDisponible(12);

        // Assert
        assertTrue(disponible);
        RecordedRequest peticion = servidor.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(peticion);
        assertEquals("GET", peticion.getMethod());
        assertEquals("/api/v1/equipos/12", peticion.getPath());
    }

    @Test
    void estaDisponible_equipoPrestado_devuelveFalso() {
        // Arrange
        responder(200, "{\"id\": 12, \"nombre\": \"Portatil\", \"estado\": \"prestado\"}");

        // Act
        boolean disponible = adaptador.estaDisponible(12);

        // Assert
        assertFalse(disponible);
    }

    @Test
    void estaDisponible_equipoNoExiste404_devuelveFalso() {
        // Arrange
        responder(404, "{\"title\": \"No encontrado\"}");

        // Act
        boolean disponible = adaptador.estaDisponible(99);

        // Assert
        assertFalse(disponible);
    }

    @Test
    void estaDisponible_errorDelServidor500_lanzaServicioNoDisponible() {
        // Arrange
        responder(500, "{\"title\": \"Error interno\"}");

        // Act
        ServicioNoDisponible error = assertThrows(ServicioNoDisponible.class,
                () -> adaptador.estaDisponible(12));

        // Assert
        assertEquals("HTTP 500", error.getMessage());
    }

    // ---- Pruebas agregadas en la Parte 5 para cubrir ramas sin ejecutar ----

    @Test
    void estaDisponible_jsonMalformado_lanzaServicioNoDisponible() {
        // Arrange
        responder(200, "{esto no es json");

        // Act
        ServicioNoDisponible error = assertThrows(ServicioNoDisponible.class,
                () -> adaptador.estaDisponible(12));

        // Assert
        assertTrue(error.getMessage().startsWith("JSON inválido"));
    }

    @Test
    void estaDisponible_cuerpoVacio_lanzaServicioNoDisponible() {
        // Arrange
        responder(200, "");

        // Act
        ServicioNoDisponible error = assertThrows(ServicioNoDisponible.class,
                () -> adaptador.estaDisponible(12));

        // Assert
        assertEquals("Respuesta vacía", error.getMessage());
    }

    @Test
    void estaDisponible_servidorApagado_lanzaServicioNoDisponible() throws IOException {
        // Arrange: un segundo servidor que se apaga, así nadie escucha en su puerto
        MockWebServer servidorApagado = new MockWebServer();
        servidorApagado.start();
        String urlSinServidor = servidorApagado.url("/").toString();
        servidorApagado.shutdown();
        DisponibilidadEquiposHttp adaptadorSinServidor = new DisponibilidadEquiposHttp(urlSinServidor);

        // Act + Assert
        assertThrows(ServicioNoDisponible.class, () -> adaptadorSinServidor.estaDisponible(12));
    }
}
