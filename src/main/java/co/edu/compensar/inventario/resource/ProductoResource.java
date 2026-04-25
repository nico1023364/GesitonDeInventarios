package co.edu.compensar.inventario.resource;

import co.edu.compensar.inventario.model.Producto;
import co.edu.compensar.inventario.service.ProductoService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import java.util.Map;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductoResource {

    private final ProductoService service = new ProductoService();

    @GET
    public List<Producto> listar() {
        return service.listar();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Producto p = service.buscarPorId(id);
        if (p == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(p).build();
    }

    @POST
    public Response crear(Producto producto) {
        try {
            Producto creado = service.crear(producto);
            return Response.status(Response.Status.CREATED).entity(creado).build();
        } catch (IllegalArgumentException ex) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(Map.of("error", ex.getMessage())).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, Producto producto) {
        Producto act = service.actualizar(id, producto);
        if (act == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(act).build();
    }

    @DELETE
    @Path("/{id}")
    public Response eliminar(@PathParam("id") Long id) {
        boolean ok = service.eliminar(id);
        if (!ok) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.noContent().build();
    }
}
