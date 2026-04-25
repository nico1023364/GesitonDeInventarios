package co.edu.compensar.inventario.dto;

public class DetalleRequest {

    private Long idProducto;
    private Integer cantidad;

    public DetalleRequest() {}

    public Long getIdProducto() { return idProducto; }
    public void setIdProducto(Long idProducto) { this.idProducto = idProducto; }
    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
