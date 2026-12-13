package pe.restaurante.dao;

import pe.restaurante.modelo.Comprobante;
import pe.restaurante.modelo.TipoComprobante;

public interface ComprobanteDAO {

    Comprobante guardar(Comprobante comprobante);

    /** Número correlativo siguiente para la serie del tipo indicado. */
    int siguienteCorrelativo(TipoComprobante tipo);
}
