package co.edu.compensar.inventario.resource;

import co.edu.compensar.inventario.model.Proveedor;
import co.edu.compensar.inventario.service.ProveedorService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/proveedores")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProveedorResource {

    private final ProveedorService service = new ProveedorService();

    @GET
    public List<Proveedor> listar() {
        return service.listar();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Proveedor p = service.buscarPorId(id);
        if (p == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(p).build();
    }

    @POST
    public Response crear(Proveedor proveedor) {
        Proveedor creado = service.crear(proveedor);
        return Response.status(Response.Status.CREATED).entity(creado).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, Proveedor proveedor) {
        Proveedor act = service.actualizar(id, proveedor);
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
