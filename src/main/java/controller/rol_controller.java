/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.Rol;
import gt.edu.miumg.repository.rol_respository;
import java.util.List;
import javax.inject.Inject;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.core.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

/**
 *
 * @author Jose
 */
@Path("/rol")
public class rol_controller {
    @Inject
    rol_respository rolRepo;
    @GET
    public Response findRol() {
        JSONObject JsonRespuesta = new JSONObject();
        try {

            List<Rol> lstRol = rolRepo.findRol();

            ObjectMapper objMapper = new ObjectMapper();
            String jsonArray = objMapper.writeValueAsString(lstRol);
            JSONParser parser = new JSONParser();

            JSONArray jsonRol = (JSONArray) parser.parse(jsonArray);
            JsonRespuesta.put("Estado", 1);
            JsonRespuesta.put("Mensaje", "Consulta Exitosa");
            JsonRespuesta.put("Roles", jsonRol);

            return Response.ok().entity(JsonRespuesta).build();
        } catch (Exception e) {
            JsonRespuesta.put("Estado", 0);
            JsonRespuesta.put("Mensaje", "Consulta No Exitosa");
            return Response.serverError().build();
        }

    }
    
}
