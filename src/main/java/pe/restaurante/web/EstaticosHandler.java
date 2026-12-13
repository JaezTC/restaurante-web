package pe.restaurante.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

/** Sirve la interfaz web. Solo entrega una lista fija de archivos (sin acceso al disco). */
final class EstaticosHandler implements HttpHandler {

    private static final Map<String, String> TIPOS = Map.of(
            "/index.html", "text/html; charset=utf-8",
            "/app.js", "text/javascript; charset=utf-8",
            "/estilos.css", "text/css; charset=utf-8");

    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        try (intercambio) {
            String ruta = intercambio.getRequestURI().getPath();
            String archivo = "/".equals(ruta) ? "/index.html" : ruta;
            String tipo = TIPOS.get(archivo);
            if (tipo == null) {
                intercambio.sendResponseHeaders(404, -1);
                return;
            }
            try (InputStream entrada = EstaticosHandler.class.getResourceAsStream("/web" + archivo)) {
                byte[] bytes = entrada.readAllBytes();
                intercambio.getResponseHeaders().set("Content-Type", tipo);
                intercambio.sendResponseHeaders(200, bytes.length);
                intercambio.getResponseBody().write(bytes);
            }
        }
    }
}
