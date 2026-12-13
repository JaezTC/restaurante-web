package pe.restaurante;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.UUID;
import pe.restaurante.dao.CamareroDAOJdbc;
import pe.restaurante.dao.ComprobanteDAOJdbc;
import pe.restaurante.dao.ConexionBD;
import pe.restaurante.dao.PedidoDAOJdbc;
import pe.restaurante.dao.PlatoDAOJdbc;
import pe.restaurante.servicio.FacturacionService;
import pe.restaurante.servicio.PedidoService;

/** Arma el sistema completo sobre una base de datos H2 en memoria, aislada por prueba. */
public final class EntornoPrueba {

    public static final int NUMERO_MESAS = 10;
    public static final String DNI_CAMARERO = "45678912";
    public static final Clock RELOJ_FIJO =
            Clock.fixed(Instant.parse("2026-12-02T18:30:00Z"), ZoneId.of("America/Lima"));

    public final ConexionBD conexion;
    public final PedidoDAOJdbc pedidoDAO;
    public final PlatoDAOJdbc platoDAO;
    public final ComprobanteDAOJdbc comprobanteDAO;
    public final PedidoService pedidoService;
    public final FacturacionService facturacionService;

    public EntornoPrueba() {
        conexion = new ConexionBD("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        conexion.inicializarEsquema();
        pedidoDAO = new PedidoDAOJdbc(conexion);
        platoDAO = new PlatoDAOJdbc(conexion);
        comprobanteDAO = new ComprobanteDAOJdbc(conexion);
        pedidoService = new PedidoService(pedidoDAO, platoDAO, new CamareroDAOJdbc(conexion),
                NUMERO_MESAS, RELOJ_FIJO);
        facturacionService = new FacturacionService(pedidoDAO, comprobanteDAO, RELOJ_FIJO);
    }
}
