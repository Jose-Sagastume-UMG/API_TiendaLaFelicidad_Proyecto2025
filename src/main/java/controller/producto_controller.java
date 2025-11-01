package controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.Producto;
import gt.edu.miumg.repository.producto_repository;
import java.util.List;
import javax.inject.Inject;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 *
 * @author Tecno
 */
@Path("/producto")
public class producto_controller {

    @Inject
    producto_repository productoRepo;

    @POST
    public Response saverNewUser(Producto nuevoProducto) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            productoRepo.create(nuevoProducto);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("mensaje", "Producto creado exitosamente");

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "producto No Creado");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }

    @GET
    public Response findUsuario() {
        try {
            List<Producto> lstProducto = productoRepo.findProducto();
            JSONObject JsonRespuesta = new JSONObject();
            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta Exitosa");
            JsonRespuesta.put("producto", lstProducto);  
            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            e.printStackTrace();
            JSONObject JsonRespuesta = new JSONObject();
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Consulta No Exitosa");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }

    @GET
    @Path("{id}")
    public Response findProductoById(@PathParam("id") int id) {
        JSONObject JsonRespuesta = new JSONObject();
        try {
            Producto producto = productoRepo.findById(id);
            if (producto == null) {
                JsonRespuesta.put("Estado", 0);
                JsonRespuesta.put("Mensaje", "Producto no encontrado");
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(JsonRespuesta)
                        .build();
            }
            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta Exitosa");
            JsonRespuesta.put("Producto", producto);
            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Error en la consulta");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }

    @PUT
    @Path("{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    public Response updateUsuario(@PathParam("id") int id, Producto productoActualizado) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            // Buscar el usuario existente por ID
            Producto usuarioExistente = productoRepo.findById(id);

            if (usuarioExistente == null) {
                JsonRespuesta.put("Estado", 0);
                JsonRespuesta.put("Mensaje", "ID no encontrado");
                return Response.status(Response.Status.NOT_FOUND)
                        .entity(JsonRespuesta)
                        .build();
            }

            // Asignar el ID al objeto recibido para actualizar correctamente
            productoActualizado.setIdProducto(id);
            productoRepo.updateProducto(productoActualizado);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Producto actualizado exitosamente");

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Error al actualizar");
            return Response.serverError()
                    .entity(JsonRespuesta)
                    .build();
        }
    }

}
