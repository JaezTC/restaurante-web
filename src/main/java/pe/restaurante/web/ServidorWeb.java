package pe.restaurante.web;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.time.Clock;
import java.util.concurrent.Executors;
import pe.restaurante.dao.CamareroDAO;
import pe.restaurante.dao.CamareroDAOJdbc;
import pe.restaurante.dao.ComprobanteDAOJdbc;
import pe.restaurante.dao.ConexionBD;
import pe.restaurante.dao.PedidoDAO;
import pe.restaurante.dao.PedidoDAOJdbc;
import pe.restaurante.dao.PlatoDAO;
import pe.restaurante.dao.PlatoDAOJdbc;
import pe.restaurante.servicio.FacturacionService;
import pe.restaurante.servicio.PedidoService;

/** Punto de entrada de la aplicación web. */
public final class ServidorWeb {

    private static final int HILOS = 16;

    private ServidorWeb() {
    }

    public static void main(String[] args) throws IOException {
        // Evita la espera de ~40 ms por respuesta (algoritmo de Nagle) del servidor HTTP del JDK.
        System.setProperty("sun.net.httpserver.nodelay", "true");
        // Sin HOST solo escucha en el propio equipo; en el contenedor se define HOST para publicar el puerto.
        String host = System.getenv("HOST");
        int puerto = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        InetAddress direccion = host == null ? InetAddress.getLoopbackAddress() : InetAddress.getByName(host);
        HttpServer servidor = crear(new InetSocketAddress(direccion, puerto),
                ConexionBD.desdePropiedadesDelSistema(),
                Integer.getInteger("restaurante.mesas", 20), Clock.systemDefaultZone());
        servidor.start();
        System.out.println("Restaurante Web disponible en el puerto " + servidor.getAddress().getPort());
    }

    /** Arma las dependencias y devuelve el servidor sin iniciar (lo usan también las pruebas). */
    static HttpServer crear(InetSocketAddress direccion, ConexionBD conexion, int mesas, Clock reloj)
            throws IOException {
        conexion.inicializarEsquema();
        PlatoDAO platos = new PlatoDAOJdbc(conexion);
        CamareroDAO camareros = new CamareroDAOJdbc(conexion);
        PedidoDAO pedidoDAO = new PedidoDAOJdbc(conexion);
        PedidoService pedidos = new PedidoService(pedidoDAO, platos, camareros, mesas, reloj);
        FacturacionService facturacion =
                new FacturacionService(pedidoDAO, new ComprobanteDAOJdbc(conexion), reloj);

        HttpServer servidor = HttpServer.create(direccion, 0);
        servidor.createContext("/api", new ApiHandler(pedidos, facturacion, platos, camareros));
        servidor.createContext("/", new EstaticosHandler());
        servidor.setExecutor(Executors.newFixedThreadPool(HILOS));
        return servidor;
    }
}
