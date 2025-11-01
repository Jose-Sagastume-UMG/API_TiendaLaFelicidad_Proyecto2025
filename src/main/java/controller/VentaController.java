package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.Venta;
import gt.edu.miumg.repository.VentaRepository;
import java.util.List;
import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

@Path("/venta")
public class VentaController {

    @Inject
    VentaRepository ventaRepo;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createVenta(Venta nuevaVenta) {
        JSONObject json = new JSONObject();
        try {
            ventaRepo.create(nuevaVenta);
            json.put("Estado", 1);
            json.put("Mensaje", "Venta creada exitosamente");
            return Response.ok().entity(json).build();
        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error al crear venta");
            return Response.serverError().entity(json).build();
        }
    }

    @GET
    public Response getAllVentas() {
        JSONObject json = new JSONObject();
        try {
            List<Venta> ventas = ventaRepo.findAllVentas();
            ObjectMapper mapper = new ObjectMapper();
            String jsonArray = mapper.writeValueAsString(ventas);
            JSONArray ventasArray = (JSONArray) new JSONParser().parse(jsonArray);
            json.put("Estado", 1);
            json.put("Mensaje", "Consulta exitosa");
            json.put("Ventas", ventasArray);
            return Response.ok().entity(json).build();
        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error en la consulta");
            return Response.serverError().entity(json).build();
        }
    }

    @GET
    @Path("{id}")
    public Response getVentaById(@PathParam("id") int id) {
        JSONObject json = new JSONObject();
        try {
            Venta venta = ventaRepo.findById(id);
            if (venta == null) {
                json.put("Estado", 0);
                json.put("Mensaje", "Venta no encontrada");
                return Response.status(Response.Status.NOT_FOUND).entity(json).build();
            }
            json.put("Estado", 1);
            json.put("Mensaje", "Consulta exitosa");
            json.put("Venta", venta);
            return Response.ok().entity(json).build();
        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error en la consulta");
            return Response.serverError().entity(json).build();
        }
    }
}
