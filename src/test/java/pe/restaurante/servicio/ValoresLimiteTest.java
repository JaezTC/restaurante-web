package pe.restaurante.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;
import pe.restaurante.EntornoPrueba;

/** Casos añadidos tras el experimento de inyección de fallos (los fallos F2 y F5 no se detectaban). */
class ValoresLimiteTest {

    private static final List<ItemSolicitado> UN_PLATO = List.of(new ItemSolicitado("P001", 1));
    private final EntornoPrueba entorno = new EntornoPrueba();

    @Test
    void cp14AceptaLasMesasDelLimite() {
        for (int mesa : new int[] {1, EntornoPrueba.NUMERO_MESAS}) {
            assertEquals(mesa, entorno.pedidoService
                    .registrarPedido(mesa, EntornoPrueba.DNI_CAMARERO, UN_PLATO).getNumeroMesa());
        }
    }

    @Test
    void cp15RechazaDniDeSieteONueveDigitos() {
        long id = entorno.pedidoService.registrarPedido(1, EntornoPrueba.DNI_CAMARERO, UN_PLATO).getId();
        for (String dni : new String[] {"1234567", "123456789"}) {
            assertThrows(ValidacionException.class, () -> entorno.facturacionService.emitirBoleta(id, dni));
        }
    }
}
