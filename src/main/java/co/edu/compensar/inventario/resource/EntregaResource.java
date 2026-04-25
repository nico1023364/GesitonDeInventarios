package co.edu.compensar.inventario.resource;

import co.edu.compensar.inventario.dto.EntregaRequest;
import co.edu.compensar.inventario.model.HistorialEntrega;
import co.edu.compensar.inventario.service.EntregaService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

/**
 * Recurso REST para gestion del historial de entregas.
 *
 * Las entregas se generan automaticamente al crear pedidos y al cambiar
 * estados, pero tambien pueden registrarse o eliminarse manualmente
 * desde aqui.
 */
@Path("/entregas")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class EntregaResource {

    private final EntregaService service = new EntregaService();

    @GET
    public List<HistorialEntrega> listarTodas() {
        return service.listarTodas();
    }

    /**
     * POST /api/entregas
     * Permite programar/registrar una entrega manualmente con fecha personalizada.
     * Body: { "idPedido": 1, "fechaEntrega": "2026-05-15", "estadoEntrega": "en proceso" }
     */
    @POST
    public Response registrar(EntregaRequest req) {
        try {
            HistorialEntrega entrega = service.registrarEntrega(req);
            return Response.status(Response.Status.CREATED).entity(entrega).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", ex.getMessage())).build();
        }
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        boolean ok = service.eliminarEntrega(id);
        if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.noContent().build();
    }

    /**
     * GET /api/entregas/cliente/{idCliente}
     * Endpoint requerido por el parcial: historial de entregas por cliente.
     */
    @GET
    @Path("/cliente/{idCliente}")
    public List<HistorialEntrega> historialPorCliente(@PathParam("idCliente") Long idCliente) {
        return service.listarPorCliente(idCliente);
    }

    /**
     * GET /api/entregas/pedido/{idPedido}
     * Filtra el historial por un pedido especifico.
     */
    @GET
    @Path("/pedido/{idPedido}")
    public List<HistorialEntrega> historialPorPedido(@PathParam("idPedido") Long idPedido) {
        return service.listarPorPedido(idPedido);
    }
}
