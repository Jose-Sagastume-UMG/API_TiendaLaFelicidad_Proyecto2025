/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.Cliente;
import gt.edu.miumg.repository.cliente_respository;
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
@Path("/cliente")
public class cliente_controller {

    @Inject
    cliente_respository clienteRepo;

    @POST
    public Response saveNewClient(Cliente nuevoCliente) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            clienteRepo.create(nuevoCliente);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Cliente creado exitosamente");

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Cliente no creado");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }


    @GET
    public Response findCliente() {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            List<Cliente> lstCliente = clienteRepo.findCliente();

            ObjectMapper objMapper = new ObjectMapper();
            String jsonArray = objMapper.writeValueAsString(lstCliente);
            JSONParser parser = new JSONParser();

            JSONArray jsonClientes = (JSONArray) parser.parse(jsonArray);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta exitosa");
            JsonRespuesta.put("Clientes", jsonClientes);

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Consulta no exitosa");
            return Response.serverError().entity(JsonRespuesta).build();
        }
    }


    @GET
    @Path("{id}")
    public Response findClienteById(@PathParam("id") int id) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
            Cliente cliente = clienteRepo.findById(id);

            if (cliente == null) {
                JsonRespuesta.put("Estado", 0);
                JsonRespuesta.put("Mensaje", "Cliente no encontrado");
                return Response.status(Response.Status.NOT_FOUND)
                               .entity(JsonRespuesta)
                               .build();
            }

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta exitosa");
            JsonRespuesta.put("Cliente", cliente);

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
    public Response updateCliente(@PathParam("id") int id, Cliente clienteActualizado) {
        JSONObject JsonRespuesta = new JSONObject();

        try {
        
            Cliente clienteExistente = clienteRepo.findById(id);

            if (clienteExistente == null) {
                JsonRespuesta.put("Estado", 0);
                JsonRespuesta.put("Mensaje", "ID no encontrado");
                return Response.status(Response.Status.NOT_FOUND)
                               .entity(JsonRespuesta)
                               .build();
            }

          
            clienteActualizado.setIdCliente(id);
            clienteRepo.updateCliente(clienteActualizado);

            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Cliente actualizado exitosamente");

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Error al actualizar");
            return Response.serverError()
                           .entity(JsonRespuesta)
                           .build();
        }
    }
  
@GET
@Path("/nit/{nit}")
public Response findClienteByNit(@PathParam("nit") String nit) {
    JSONObject JsonRespuesta = new JSONObject();
    try {
        Cliente cliente = clienteRepo.findByNit(nit);
        if (cliente == null) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Cliente no encontrado");
            return Response.status(Response.Status.NOT_FOUND)
                           .entity(JsonRespuesta)
                           .build();
        }

        JsonRespuesta.put("Estado", 1);
        JsonRespuesta.put("Mensaje", "Consulta exitosa");
        JsonRespuesta.put("Cliente", cliente);

        return Response.ok().entity(JsonRespuesta).build();
    } catch (Exception e) {
        JsonRespuesta.put("Estado", 0);
        JsonRespuesta.put("Mensaje", "Error en la consulta");
        return Response.serverError().entity(JsonRespuesta).build();
    }
}

}
