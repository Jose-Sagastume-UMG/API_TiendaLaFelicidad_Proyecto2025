    package controller;

    import com.fasterxml.jackson.databind.ObjectMapper;
    import gt.edu.miumg.model.DetalleVenta;
    import gt.edu.miumg.repository.DetalleVentaRepository;
    import java.util.List;
    import javax.inject.Inject;
    import javax.ws.rs.*;
    import javax.ws.rs.core.MediaType;
    import javax.ws.rs.core.Response;
    import org.json.simple.JSONArray;
    import org.json.simple.JSONObject;
    import org.json.simple.parser.JSONParser;

    @Path("/detalleVenta")
    public class DetalleVentaController {

        @Inject
        DetalleVentaRepository repo;

        @POST
        @Consumes(MediaType.APPLICATION_JSON)
        public Response createDetalle(DetalleVenta detalle) {
            JSONObject json = new JSONObject();
            try {
                repo.create(detalle);
                json.put("Estado", 1);
                json.put("Mensaje", "DetalleVenta creado exitosamente");
                return Response.ok().entity(json).build();
            } catch(Exception e) {
                json.put("Estado", 0);
                json.put("Mensaje", "Error al crear DetalleVenta");
                return Response.serverError().entity(json).build();
            }
        }

        @GET
        public Response getAllDetalles() {
            JSONObject json = new JSONObject();
            try {
                List<DetalleVenta> detalles = repo.findAll().list();
                ObjectMapper mapper = new ObjectMapper();
                String jsonArray = mapper.writeValueAsString(detalles);
                JSONArray array = (JSONArray) new JSONParser().parse(jsonArray);
                json.put("Estado", 1);
                json.put("Mensaje", "Consulta exitosa");
                json.put("DetalleVentas", array);
                return Response.ok().entity(json).build();
            } catch(Exception e) {
                json.put("Estado", 0);
                json.put("Mensaje", "Error en la consulta");
                return Response.serverError().entity(json).build();
            }
        }

        @GET
        @Path("{id}")
        public Response getDetalleById(@PathParam("id") int id) {
            JSONObject json = new JSONObject();
            try {
                DetalleVenta detalle = repo.findById(id);
                if(detalle == null) {
                    json.put("Estado", 0);
                    json.put("Mensaje", "DetalleVenta no encontrado");
                    return Response.status(Response.Status.NOT_FOUND).entity(json).build();
                }
                json.put("Estado", 1);
                json.put("Mensaje", "Consulta exitosa");
                json.put("DetalleVenta", detalle);
                return Response.ok().entity(json).build();
            } catch(Exception e) {
                json.put("Estado", 0);
                json.put("Mensaje", "Error en la consulta");
                return Response.serverError().entity(json).build();
            }
        }
    }
