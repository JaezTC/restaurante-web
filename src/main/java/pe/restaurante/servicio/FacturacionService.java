package pe.restaurante.servicio;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.regex.Pattern;
import pe.restaurante.dao.ComprobanteDAO;
import pe.restaurante.dao.PedidoDAO;
import pe.restaurante.modelo.Comprobante;
import pe.restaurante.modelo.EstadoPedido;
import pe.restaurante.modelo.Pedido;
import pe.restaurante.modelo.TipoComprobante;
import pe.restaurante.reutilizable.CalculadoraImportes;
import pe.restaurante.reutilizable.DesgloseImporte;

/**
 * Módulo 2: Facturación.
 * Emite boletas y facturas reutilizando {@link CalculadoraImportes}.
 */
public class FacturacionService {

    private static final Pattern DNI = Pattern.compile("\\d{8}");
    private static final Pattern RUC = Pattern.compile("(10|15|17|20)\\d{9}");
    private static final String CLIENTE_VARIOS = "CLIENTES VARIOS";

    private final PedidoDAO pedidoDAO;
    private final ComprobanteDAO comprobanteDAO;
    private final Clock reloj;

    public FacturacionService(PedidoDAO pedidoDAO, ComprobanteDAO comprobanteDAO, Clock reloj) {
        this.pedidoDAO = pedidoDAO;
        this.comprobanteDAO = comprobanteDAO;
        this.reloj = reloj;
    }

    /** Boleta de venta; el DNI es opcional (cliente varios). */
    public Comprobante emitirBoleta(long idPedido, String dni) {
        String documento = textoOpcional(dni);
        if (documento != null && !DNI.matcher(documento).matches()) {
            throw new ValidacionException("El DNI debe tener 8 dígitos");
        }
        return emitir(idPedido, TipoComprobante.BOLETA, documento, CLIENTE_VARIOS);
    }

    public Comprobante emitirFactura(long idPedido, String ruc, String razonSocial) {
        String documento = textoOpcional(ruc);
        if (documento == null || !RUC.matcher(documento).matches()) {
            throw new ValidacionException("El RUC debe tener 11 dígitos y empezar con 10, 15, 17 o 20");
        }
        String nombre = textoOpcional(razonSocial);
        if (nombre == null) {
            throw new ValidacionException("La razón social es obligatoria para emitir factura");
        }
        return emitir(idPedido, TipoComprobante.FACTURA, documento, nombre);
    }

    /**
     * Sincronizado: verificar el pago, tomar el correlativo y guardar deben ser una sola operación;
     * si no, dos cajas a la vez obtienen el mismo número (caso CP16).
     */
    private synchronized Comprobante emitir(long idPedido, TipoComprobante tipo, String documento, String nombre) {
        Pedido pedido = buscarPedidoPorCobrar(idPedido);
        DesgloseImporte importes = CalculadoraImportes.desglosarIgv(pedido.getTotal());
        Comprobante comprobante = new Comprobante(null, idPedido, tipo, generarNumero(tipo),
                documento, nombre, importes, LocalDateTime.now(reloj));
        Comprobante guardado = comprobanteDAO.guardar(comprobante);
        pedidoDAO.actualizarEstado(idPedido, EstadoPedido.PAGADO);
        return guardado;
    }

    private Pedido buscarPedidoPorCobrar(long idPedido) {
        Pedido pedido = pedidoDAO.buscarPorId(idPedido)
                .orElseThrow(() -> new ValidacionException("El pedido " + idPedido + " no existe"));
        if (pedido.estaPagado()) {
            throw new ValidacionException("El pedido " + idPedido + " ya fue pagado");
        }
        return pedido;
    }

    private String generarNumero(TipoComprobante tipo) {
        return String.format("%s-%08d", tipo.getSerie(), comprobanteDAO.siguienteCorrelativo(tipo));
    }

    private static String textoOpcional(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
