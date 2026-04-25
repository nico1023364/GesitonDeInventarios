package co.edu.compensar.inventario.resource;

import co.edu.compensar.inventario.dto.PedidoRequest;
import co.edu.compensar.inventario.model.Pedido;
import co.edu.compensar.inventario.service.PedidoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/pedidos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class PedidoResource {

    private final PedidoService service = new PedidoService();

    @GET
    public List<Pedido> listar() {
        return service.listar();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Pedido p = service.buscarPorId(id);
        if (p == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(p).build();
    }

    @GET
    @Path("/cliente/{idCliente}")
    public List<Pedido> listarPorCliente(@PathParam("idCliente") Long idCliente) {
        return service.listarPorCliente(idCliente);
    }

    /**
     * POST /api/pedidos
     * Crea un pedido con multiples productos y descuenta stock automaticamente.
     * Body JSON:
     * {
     *   "idCliente": 1,
     *   "detalles": [
     *      { "idProducto": 1, "cantidad": 2 },
     *      { "idProducto": 3, "cantidad": 1 }
     *   ]
     * }
     */
    @POST
    public Response crear(PedidoRequest req) {
        try {
            Pedido pedido = service.crearPedido(req);
            return Response.status(Response.Status.CREATED).entity(pedido).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", ex.getMessage())).build();
        } catch (IllegalStateException ex) {
            // Stock insuficiente
            return Response.status(Response.Status.CONFLICT)
                    .entity(Map.of("error", ex.getMessage())).build();
        }
    }

    /**
     * PUT /api/pedidos/{id}/estado?valor=entregado
     * Cambia el estado del pedido.
     */
    @PUT
    @Path("/{id}/estado")
    public Response cambiarEstado(@PathParam("id") Long id, @QueryParam("valor") String estado) {
        try {
            Pedido p = service.cambiarEstado(id, estado);
            if (p == null) return Response.status(Response.Status.NOT_FOUND).build();
            return Response.ok(p).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", ex.getMessage())).build();
        }
    }
}
