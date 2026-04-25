package co.edu.compensar.inventario.resource;

import co.edu.compensar.inventario.model.Cliente;
import co.edu.compensar.inventario.service.ClienteService;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;

@Path("/clientes")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ClienteResource {

    private final ClienteService service = new ClienteService();

    @GET
    public List<Cliente> listar() {
        return service.listar();
    }

    @GET
    @Path("/{id}")
    public Response buscar(@PathParam("id") Long id) {
        Cliente c = service.buscarPorId(id);
        if (c == null) return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(c).build();
    }

    @POST
    public Response crear(Cliente cliente) {
        Cliente creado = service.crear(cliente);
        return Response.status(Response.Status.CREATED).entity(creado).build();
    }

    @PUT
    @Path("/{id}")
    public Response actualizar(@PathParam("id") Long id, Cliente cliente) {
        Cliente act = service.actualizar(id, cliente);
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
