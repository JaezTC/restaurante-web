package pe.restaurante.servicio;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;
import pe.restaurante.EntornoPrueba;

/** CP16: varias cajas emiten comprobantes al mismo tiempo, como ocurre en un servidor web. */
class FacturacionConcurrenteTest {

    private static final int PEDIDOS = 50;
    private static final int HILOS = 10;

    @Test
    void cp16EmiteSinNumerosDuplicados() throws Exception {
        EntornoPrueba entorno = new EntornoPrueba();
        List<Callable<String>> tareas = new ArrayList<>();
        for (int i = 0; i < PEDIDOS; i++) {
            long id = entorno.pedidoService.registrarPedido(1, EntornoPrueba.DNI_CAMARERO,
                    List.of(new ItemSolicitado("P001", 1))).getId();
            tareas.add(() -> entorno.facturacionService.emitirBoleta(id, null).numero());
        }
        ExecutorService cajas = Executors.newFixedThreadPool(HILOS);
        List<String> numeros = new ArrayList<>();
        int errores = 0;
        for (Future<String> resultado : cajas.invokeAll(tareas)) {
            try {
                numeros.add(resultado.get());
            } catch (ExecutionException e) {
                errores++;
            }
        }
        cajas.shutdown();
        System.out.println("CP16: emitidos=" + numeros.size() + " errores=" + errores);
        assertEquals(0, errores, "comprobantes rechazados por número duplicado");
        assertEquals(PEDIDOS, numeros.stream().distinct().count());
    }
}
