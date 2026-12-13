package pe.restaurante.servicio;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import pe.restaurante.EntornoPrueba;
import pe.restaurante.modelo.Comprobante;
import pe.restaurante.modelo.TipoComprobante;

/** Módulo 2: Facturación (reutiliza CalculadoraImportes). */
class FacturacionServiceTest {

    private EntornoPrueba entorno;
    private long idPedido;

    @BeforeEach
    void preparar() {
        entorno = new EntornoPrueba();
        idPedido = entorno.pedidoService.registrarPedido(4, EntornoPrueba.DNI_CAMARERO,
                List.of(new ItemSolicitado("P003", 2), new ItemSolicitado("B002", 2))).getId();
    }

    @Test
    @DisplayName("CP09 - Emite boleta con el total del pedido y lo marca como pagado")
    void cp09EmiteBoleta() {
        Comprobante boleta = entorno.facturacionService.emitirBoleta(idPedido, "");

        assertAll(
                () -> assertNotNull(boleta.id()),
                () -> assertEquals(TipoComprobante.BOLETA, boleta.tipo()),
                () -> assertEquals("B001-00000001", boleta.numero()),
                () -> assertNull(boleta.documentoCliente()),
                () -> assertEquals(new BigDecimal("83.00"), boleta.importes().total()),
                () -> assertEquals(new BigDecimal("70.34"), boleta.importes().baseImponible()),
                () -> assertEquals(new BigDecimal("12.66"), boleta.importes().igv()),
                () -> assertTrue(entorno.pedidoDAO.buscarPorId(idPedido).orElseThrow().estaPagado()),
                () -> assertTrue(entorno.pedidoService.listarPendientesDePago().isEmpty()));
    }

    @Test
    @DisplayName("CP09 - Emite factura con RUC válido y numeración correlativa por serie")
    void cp09EmiteFacturaCorrelativa() {
        Comprobante factura = entorno.facturacionService.emitirFactura(idPedido, "20123456789", "Empresa SAC");
        long otroPedido = entorno.pedidoService.registrarPedido(1, EntornoPrueba.DNI_CAMARERO,
                List.of(new ItemSolicitado("D001", 1))).getId();
        Comprobante segunda = entorno.facturacionService.emitirFactura(otroPedido, "10456789123", "Juan Pérez");

        assertEquals("F001-00000001", factura.numero());
        assertEquals("F001-00000002", segunda.numero());
        assertEquals("Empresa SAC", factura.nombreCliente());
        assertEquals("B001-00000001", entorno.facturacionService.emitirBoleta(
                entorno.pedidoService.registrarPedido(2, EntornoPrueba.DNI_CAMARERO,
                        List.of(new ItemSolicitado("B002", 1))).getId(), "12345678").numero());
    }

    @ParameterizedTest(name = "RUC \"{0}\"")
    @ValueSource(strings = {"", "123", "30123456789", "2012345678A", "201234567890"})
    @DisplayName("CP10 - Rechaza facturas con RUC inválido")
    void cp10RechazaRucInvalido(String ruc) {
        assertThrows(ValidacionException.class,
                () -> entorno.facturacionService.emitirFactura(idPedido, ruc, "Empresa SAC"));
    }

    @Test
    @DisplayName("CP10 - Rechaza cobrar dos veces, pedidos inexistentes, DNI y razón social inválidos")
    void cp10RechazaCasosInvalidos() {
        FacturacionService servicio = entorno.facturacionService;
        assertThrows(ValidacionException.class, () -> servicio.emitirBoleta(idPedido, "1234"));
        assertThrows(ValidacionException.class, () -> servicio.emitirFactura(idPedido, "20123456789", " "));
        assertThrows(ValidacionException.class, () -> servicio.emitirBoleta(999, null));

        servicio.emitirBoleta(idPedido, null);
        ValidacionException ex = assertThrows(ValidacionException.class,
                () -> servicio.emitirBoleta(idPedido, null));
        assertTrue(ex.getMessage().contains("ya fue pagado"));
    }
}
