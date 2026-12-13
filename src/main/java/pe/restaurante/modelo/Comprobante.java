package pe.restaurante.modelo;

import java.time.LocalDateTime;
import pe.restaurante.reutilizable.DesgloseImporte;

/** Boleta o factura emitida al cerrar la cuenta de un pedido. */
public record Comprobante(
        Long id,
        long idPedido,
        TipoComprobante tipo,
        String numero,
        String documentoCliente,
        String nombreCliente,
        DesgloseImporte importes,
        LocalDateTime fechaEmision) {

    public Comprobante conId(Long nuevoId) {
        return new Comprobante(nuevoId, idPedido, tipo, numero, documentoCliente,
                nombreCliente, importes, fechaEmision);
    }
}
