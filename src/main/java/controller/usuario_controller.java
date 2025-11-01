/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.Usuario;
import gt.edu.miumg.repository.usuario_respository;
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

/**
 *
 * @author Jose
 */
@Path("/usuario")
public class usuario_controller {

    @Inject
    usuario_respository usuarioRepo;

    @POST
    public Response saverNewUser(Usuario nuevoUsuario) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            usuarioRepo.create(nuevoUsuario);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("mensaje", "Usuario creado exitosamente");

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Usuario No Creado");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }

    @GET
    public Response findUsuario() {
        JSONObject JsonRespuesta = new JSONObject();

        try {

            List<Usuario> lstUsuario = usuarioRepo.findUsuario();
            ObjectMapper objMapper = new ObjectMapper();
            String jsonArray = objMapper.writeValueAsString(lstUsuario);
            JSONParser parser = new JSONParser();

            JSONArray jsonUsuarios = (JSONArray) parser.parse(jsonArray);
            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta Exitosa");
            JsonRespuesta.put("Usuerios", jsonUsuarios);
            return Response.ok().entity(JsonRespuesta).build();
        }catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Consulta No Exitosa");
            return Response.serverError().build();
        }
    }
    @GET
@Path("{id}")
public Response findUsuarioById(@PathParam("id") int id) {
    JSONObject JsonRespuesta = new JSONObject();

    try {
        Usuario usuario = usuarioRepo.findById(id);

        if (usuario == null) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Usuario no encontrado");
            return Response.status(Response.Status.NOT_FOUND)
                           .entity(JsonRespuesta)
                           .build();
        }

        JsonRespuesta.put("Estado", 1);
        JsonRespuesta.put("Mensaje", "Consulta Exitosa");
        JsonRespuesta.put("Usuario", usuario);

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
public Response updateUsuario(@PathParam("id") int id, Usuario usuarioActualizado) {
    JSONObject JsonRespuesta = new JSONObject();

    try {

        Usuario usuarioExistente = usuarioRepo.findById(id);

        if (usuarioExistente == null) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "ID no encontrado");
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(JsonRespuesta)
                    .build();
        }

        usuarioActualizado.setIdUsuario(id);
        usuarioRepo.updateUsuario(usuarioActualizado);

        JsonRespuesta.put("Estado", 1);
        JsonRespuesta.put("Mensaje", "Usuario actualizado exitosamente");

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
