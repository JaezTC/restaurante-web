package pe.restaurante.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import pe.restaurante.reutilizable.CalculadoraImportes;

/** Pedido tomado por un camarero en una mesa. */
public class Pedido {

    private Long id;
    private final int numeroMesa;
    private final String dniCamarero;
    private final LocalDateTime fechaHora;
    private EstadoPedido estado;
    private final List<DetallePedido> detalles = new ArrayList<>();

    public Pedido(int numeroMesa, String dniCamarero, LocalDateTime fechaHora) {
        this.numeroMesa = numeroMesa;
        this.dniCamarero = dniCamarero;
        this.fechaHora = fechaHora;
        this.estado = EstadoPedido.REGISTRADO;
    }

    public void agregarDetalle(DetallePedido detalle) {
        detalles.add(detalle);
    }

    public BigDecimal getTotal() {
        return CalculadoraImportes.calcularTotal(detalles);
    }

    public boolean estaPagado() {
        return estado == EstadoPedido.PAGADO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public String getDniCamarero() {
        return dniCamarero;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public EstadoPedido getEstado() {
        return estado;
    }

    public void setEstado(EstadoPedido estado) {
        this.estado = estado;
    }

    public List<DetallePedido> getDetalles() {
        return Collections.unmodifiableList(detalles);
    }
}
