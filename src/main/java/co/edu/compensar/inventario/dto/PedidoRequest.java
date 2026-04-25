package co.edu.compensar.inventario.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO que se recibe en POST /api/pedidos para crear un pedido con varios productos.
 * Estructura JSON esperada:
 * {
 *   "idCliente": 1,
 *   "detalles": [
 *      { "idProducto": 1, "cantidad": 2 },
 *      { "idProducto": 3, "cantidad": 1 }
 *   ]
 * }
 */
public class PedidoRequest {

    private Long idCliente;
    private List<DetalleRequest> detalles = new ArrayList<>();

    public PedidoRequest() {}

    public Long getIdCliente() { return idCliente; }
    public void setIdCliente(Long idCliente) { this.idCliente = idCliente; }
    public List<DetalleRequest> getDetalles() { return detalles; }
    public void setDetalles(List<DetalleRequest> detalles) { this.detalles = detalles; }
}
