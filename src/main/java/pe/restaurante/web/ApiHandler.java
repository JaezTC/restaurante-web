package pe.restaurante.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import pe.restaurante.dao.CamareroDAO;
import pe.restaurante.dao.PlatoDAO;
import pe.restaurante.modelo.Comprobante;
import pe.restaurante.modelo.Pedido;
import pe.restaurante.servicio.FacturacionService;
import pe.restaurante.servicio.ItemSolicitado;
import pe.restaurante.servicio.PedidoService;
import pe.restaurante.servicio.ValidacionException;

/** API REST bajo {@code /api}: traduce peticiones HTTP a llamadas de los servicios. */
final class ApiHandler implements HttpHandler {

    private static final Logger LOG = Logger.getLogger(ApiHandler.class.getName());
    private static final int TAMANO_MAXIMO = 8192;

    private final PedidoService pedidos;
    private final FacturacionService facturacion;
    private final PlatoDAO platos;
    private final CamareroDAO camareros;

    ApiHandler(PedidoService pedidos, FacturacionService facturacion, PlatoDAO platos, CamareroDAO camareros) {
        this.pedidos = pedidos;
        this.facturacion = facturacion;
        this.platos = platos;
        this.camareros = camareros;
    }

    @Override
    public void handle(HttpExchange intercambio) throws IOException {
        try (intercambio) {
            int estado = 200;
            Object cuerpo;
            try {
                String ruta = intercambio.getRequestMethod() + " " + intercambio.getRequestURI().getPath();
                cuerpo = atender(ruta, intercambio);
                if (cuerpo == null) {
                    estado = 404;
                    cuerpo = Map.of("error", "Recurso no encontrado");
                }
            } catch (ValidacionException e) {
                estado = 400;
                cuerpo = Map.of("error", e.getMessage());
            } catch (IllegalArgumentException e) {
                estado = 400;
                cuerpo = Map.of("error", "Datos de la petición no válidos");
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Error al atender la petición", e);
                estado = 500;
                cuerpo = Map.of("error", "Error interno del servidor");
            }
            responder(intercambio, estado, cuerpo);
        }
    }

    private Object atender(String ruta, HttpExchange intercambio) throws IOException {
        return switch (ruta) {
            case "GET /api/salud" -> Map.of("estado", "OK");
            case "GET /api/carta" -> carta();
            case "GET /api/camareros" -> listaCamareros();
            case "GET /api/pedidos" -> pedidos.listarPendientesDePago().stream().map(ApiHandler::aMapa).toList();
            case "POST /api/presupuesto" ->
                    Map.of("total", pedidos.calcularPresupuesto(leerItems(leerFormulario(intercambio))));
            case "POST /api/pedidos" -> registrarPedido(leerFormulario(intercambio));
            case "POST /api/comprobantes" -> emitirComprobante(leerFormulario(intercambio));
            default -> null;
        };
    }

    private Object carta() {
        return platos.listarTodos().stream()
                .map(p -> Map.of("codigo", p.getCodigo(), "nombre", p.getNombre(),
                        "categoria", p.getCategoria(), "precio", p.getPrecio()))
                .toList();
    }

    private Object listaCamareros() {
        return camareros.listarTodos().stream()
                .map(c -> Map.of("dni", c.dni(), "nombres", c.nombres()))
                .toList();
    }

    private Object registrarPedido(Map<String, String> datos) {
        Pedido pedido = pedidos.registrarPedido(
                Integer.parseInt(datos.getOrDefault("mesa", "")), datos.get("dni"), leerItems(datos));
        return aMapa(pedido);
    }

    private Object emitirComprobante(Map<String, String> datos) {
        long id = Long.parseLong(datos.getOrDefault("idPedido", ""));
        Comprobante c = "FACTURA".equals(datos.get("tipo"))
                ? facturacion.emitirFactura(id, datos.get("documento"), datos.get("razonSocial"))
                : facturacion.emitirBoleta(id, datos.get("documento"));
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("numero", c.numero());
        mapa.put("cliente", c.nombreCliente());
        mapa.put("baseImponible", c.importes().baseImponible());
        mapa.put("igv", c.importes().igv());
        mapa.put("total", c.importes().total());
        return mapa;
    }

    private static Map<String, Object> aMapa(Pedido pedido) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("id", pedido.getId());
        mapa.put("mesa", pedido.getNumeroMesa());
        mapa.put("total", pedido.getTotal());
        mapa.put("estado", pedido.getEstado());
        return mapa;
    }

    /** Los platos llegan como {@code items=P001:2,B001:1}. */
    private static List<ItemSolicitado> leerItems(Map<String, String> datos) {
        List<ItemSolicitado> items = new ArrayList<>();
        for (String par : datos.getOrDefault("items", "").split(",")) {
            if (!par.isBlank()) {
                String[] partes = par.split(":");
                if (partes.length != 2) {
                    throw new ValidacionException("Formato de plato no válido");
                }
                items.add(new ItemSolicitado(partes[0].trim(), Integer.parseInt(partes[1].trim())));
            }
        }
        return items;
    }

    private static Map<String, String> leerFormulario(HttpExchange intercambio) throws IOException {
        String texto;
        try (InputStream entrada = intercambio.getRequestBody()) {
            byte[] bytes = entrada.readNBytes(TAMANO_MAXIMO + 1);
            if (bytes.length > TAMANO_MAXIMO) {
                throw new ValidacionException("La petición es demasiado grande");
            }
            texto = new String(bytes, StandardCharsets.UTF_8);
        }
        Map<String, String> datos = new HashMap<>();
        for (String par : texto.split("&")) {
            String[] partes = par.split("=", 2);
            if (partes.length == 2) {
                datos.put(URLDecoder.decode(partes[0], StandardCharsets.UTF_8),
                        URLDecoder.decode(partes[1], StandardCharsets.UTF_8));
            }
        }
        return datos;
    }

    private static void responder(HttpExchange intercambio, int estado, Object cuerpo) throws IOException {
        byte[] bytes = Json.escribir(cuerpo).getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        intercambio.sendResponseHeaders(estado, bytes.length);
        intercambio.getResponseBody().write(bytes);
    }
}
