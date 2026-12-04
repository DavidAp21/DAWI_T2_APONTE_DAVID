
package com.cibertec.examen;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.http.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@ActiveProfiles("test")
class ExamenDavidAponteApplicationTests {

    @LocalServerPort
    private int port;

    private final HttpClient client = HttpClient.newHttpClient();

    private final String ruta = "/api/libros";

    @Test
    void probarBiblioteca() throws Exception {

        String json = """
                {
                    "titulo": "Programacion Java",
                    "autor": "James Gosling",
                    "isbn": "9781234567890",
                    "stock": 10
                }
                """;

        // Registrar libro
        var creado = enviar("POST", ruta, json);
        assertEquals(201, creado.statusCode(), creado.body());

        String libro = creado.headers()
                .firstValue("Location").orElseThrow();

        // Listar libros
        assertEquals(200,
                enviar("GET", ruta, null).statusCode());

        // Buscar libro
        assertEquals(200,
                enviar("GET", libro, null).statusCode());

        // ISBN duplicado
        assertEquals(409,
                enviar("POST", ruta, json).statusCode());

        // Datos invalidos
        assertEquals(400,
                enviar("POST", ruta, "{}").statusCode());

        // Actualizar libro
        assertEquals(200,
                enviar("PUT", libro, json).statusCode());

        // Reservar ejemplares
        var reserva = enviar("POST", libro + "/reservas",
                "{\"cantidad\":3}");

        assertEquals(200, reserva.statusCode());

        assertTrue(reserva.body().replaceAll("\\s+", "")
                .contains("\"stock\":7"));

        // Cantidad invalida
        assertEquals(400,
                enviar("POST", libro + "/reservas",
                        "{\"cantidad\":-1}").statusCode());

        // Stock insuficiente
        assertEquals(422,
                enviar("POST", libro + "/reservas",
                        "{\"cantidad\":100}").statusCode());

        // Agotar stock
        assertEquals(200,
                enviar("POST", libro + "/reservas",
                        "{\"cantidad\":7}").statusCode());

        // Sin stock disponible
        assertEquals(409,
                enviar("POST", libro + "/reservas",
                        "{\"cantidad\":1}").statusCode());

        // Eliminar libro
        assertEquals(204,
                enviar("DELETE", libro, null).statusCode());

        // Libro inexistente
        assertEquals(404,
                enviar("GET", libro, null).statusCode());

        assertEquals(404,
                enviar("DELETE", libro, null).statusCode());
    }

    private HttpResponse<String> enviar(
            String metodo, String path, String body)
            throws Exception {

        URI base = URI.create("http://localhost:" + port);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(base.resolve(path))
                .header("Content-Type", "application/json")
                .method(metodo, body == null
                        ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body))
                .build();

        return client.send(request,
                HttpResponse.BodyHandlers.ofString());
    }
}
