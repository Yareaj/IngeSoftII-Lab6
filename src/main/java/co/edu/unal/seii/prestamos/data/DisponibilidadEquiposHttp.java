package co.edu.unal.seii.prestamos.data;

import co.edu.unal.seii.prestamos.domain.DisponibilidadEquipos;
import co.edu.unal.seii.prestamos.domain.ServicioNoDisponible;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Adaptador HTTP del contrato DisponibilidadEquipos.
 * Consulta GET {urlBase}/api/v1/equipos/{id}.
 */
public class DisponibilidadEquiposHttp implements DisponibilidadEquipos {

    static final String RUTA_EQUIPOS = "/api/v1/equipos/";
    static final String ESTADO_DISPONIBLE = "disponible";
    static final int HTTP_OK = 200;
    static final int HTTP_NO_ENCONTRADO = 404;
    private static final Duration TIEMPO_MAXIMO = Duration.ofSeconds(5);

    private final String urlBase;
    private final HttpClient cliente;
    private final Gson gson = new Gson();

    public DisponibilidadEquiposHttp(String urlBase) {
        this(urlBase, HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_1_1)
                .connectTimeout(TIEMPO_MAXIMO)
                .build());
    }

    public DisponibilidadEquiposHttp(String urlBase, HttpClient cliente) {
        // Acepta la URL con o sin "/" final para no generar rutas con "//".
        this.urlBase = urlBase.endsWith("/") ? urlBase.substring(0, urlBase.length() - 1) : urlBase;
        this.cliente = cliente;
    }

    @Override
    public boolean estaDisponible(int equipoId) {
        HttpRequest peticion = HttpRequest.newBuilder(URI.create(urlBase + RUTA_EQUIPOS + equipoId))
                .header("Accept", "application/json")
                .timeout(TIEMPO_MAXIMO)
                .GET()
                .build();

        HttpResponse<String> respuesta = enviar(peticion);
        int codigo = respuesta.statusCode();

        if (codigo == HTTP_OK) {
            EquipoRespuesta equipo = convertir(respuesta.body());
            return ESTADO_DISPONIBLE.equals(equipo.estado);
        }
        if (codigo == HTTP_NO_ENCONTRADO) {
            return false;
        }
        throw new ServicioNoDisponible("HTTP " + codigo);
    }

    private HttpResponse<String> enviar(HttpRequest peticion) {
        try {
            return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            String mensaje = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            throw new ServicioNoDisponible(mensaje, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ServicioNoDisponible("Consulta interrumpida", e);
        }
    }

    private EquipoRespuesta convertir(String cuerpo) {
        try {
            EquipoRespuesta equipo = gson.fromJson(cuerpo, EquipoRespuesta.class);
            if (equipo == null) {
                throw new ServicioNoDisponible("Respuesta vacía");
            }
            return equipo;
        } catch (JsonParseException e) {
            throw new ServicioNoDisponible("JSON inválido: " + e.getMessage(), e);
        }
    }

    /** Forma del JSON que devuelve la API: {"id": 12, "nombre": "Portatil", "estado": "disponible"}. */
    static final class EquipoRespuesta {
        int id;
        String nombre;
        String estado;
    }
}
