package pe.restaurante.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pe.restaurante.dao.ConexionBD;

/** Pruebas de integración de la API web: servidor real en un puerto libre y BD H2 en memoria. */
class ApiWebTest {

    private final HttpClient cliente = HttpClient.newHttpClient();
    private HttpServer servidor;
    private String base;

    @BeforeEach
    void iniciar() throws IOException {
        ConexionBD conexion = new ConexionBD("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        servidor = ServidorWeb.crear(new InetSocketAddress("127.0.0.1", 0), conexion, 10, Clock.systemUTC());
        servidor.start();
        base = "http://127.0.0.1:" + servidor.getAddress().getPort();
    }

    @AfterEach
    void detener() {
        servidor.stop(0);
    }

    @Test
    void cp11EntregaLaInterfazYLaCarta() throws Exception {
        assertTrue(get("/").body().contains("Registro de pedidos"));
        assertTrue(get("/api/carta").body().contains("Lomo saltado"));
        assertTrue(get("/api/camareros").body().contains("45678912"));
        assertEquals(200, get("/api/salud").statusCode());
    }

    @Test
    void cp12RegistraUnPedidoYEmiteSuBoleta() throws Exception {
        HttpResponse<String> pedido = post("/api/pedidos", "mesa=5&dni=45678912&items=P001:2,B001:1");
        assertEquals(200, pedido.statusCode());
        assertTrue(pedido.body().contains("\"total\":79.00"));

        HttpResponse<String> boleta = post("/api/comprobantes", "idPedido=1&tipo=BOLETA");
        assertTrue(boleta.body().contains("\"numero\":\"B001-00000001\""));
        assertTrue(boleta.body().contains("\"igv\":12.05"));
        assertEquals("[]", get("/api/pedidos").body());
    }

    @Test
    void cp13RespondeConErrorControlado() throws Exception {
        HttpResponse<String> mesa = post("/api/pedidos", "mesa=99&dni=45678912&items=P001:1");
        assertEquals(400, mesa.statusCode());
        assertTrue(mesa.body().contains("La mesa debe estar entre 1 y 10"));
        assertEquals(400, post("/api/pedidos", "mesa=abc&dni=45678912&items=P001:1").statusCode());
        assertEquals(400, post("/api/presupuesto", "items=P001").statusCode());
        assertEquals(404, get("/api/nada").statusCode());
        assertEquals(404, get("/../pom.xml").statusCode());
    }

    private HttpResponse<String> get(String ruta) throws Exception {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta)).GET().build());
    }

    private HttpResponse<String> post(String ruta, String formulario) throws Exception {
        return enviar(HttpRequest.newBuilder(URI.create(base + ruta))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formulario))
                .build());
    }

    private HttpResponse<String> enviar(HttpRequest peticion) throws Exception {
        return cliente.send(peticion, HttpResponse.BodyHandlers.ofString());
    }
}
