package co.edu.compensar.inventario.dto;

import java.time.LocalDate;

public class EntregaRequest {

    private Long idPedido;
    private LocalDate fechaEntrega;
    private String estadoEntrega;

    public EntregaRequest() {}

    public Long getIdPedido() { return idPedido; }
    public void setIdPedido(Long idPedido) { this.idPedido = idPedido; }
    public LocalDate getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDate fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public String getEstadoEntrega() { return estadoEntrega; }
    public void setEstadoEntrega(String estadoEntrega) { this.estadoEntrega = estadoEntrega; }
}
