package controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import gt.edu.miumg.model.*;
import gt.edu.miumg.repository.*;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

@Path("/factura")
public class FacturaController {

    @Inject
    FacturaRepository facturaRepo;

    @Inject
    VentaRepository ventaRepo;

    @Inject
    DetalleVentaRepository detalleRepo;

    @Inject
    cliente_respository clienteRepo;

    // DTO que recibimos desde frontend
    public static class FacturaDTO {

        public Integer idCliente;
        public List<ProductoDTO> productos;
        public Double total;
    }

    public static class ProductoDTO {

        public Integer idProducto;
        public Integer cantidad;
        public Double precioUnitario;
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createFactura(FacturaDTO dto) {
        JSONObject json = new JSONObject();

        try {
            // Validaciones básicas
            if (dto.total == null || dto.total <= 0) {
                json.put("Estado", 0);
                json.put("Mensaje", "Debe indicar un total válido");
                return Response.status(Response.Status.BAD_REQUEST).entity(json).build();
            }

            if (dto.productos == null || dto.productos.isEmpty()) {
                json.put("Estado", 0);
                json.put("Mensaje", "Debe agregar al menos un producto");
                return Response.status(Response.Status.BAD_REQUEST).entity(json).build();
            }

            // Si no hay cliente, usar o crear “Consumidor Final”
            if (dto.idCliente == null) {
                Cliente consumidor = clienteRepo.findByNit("CF");
                if (consumidor == null) {
                    consumidor = new Cliente();
                    consumidor.setNombre("Consumidor");
                    consumidor.setApellido("Final");
                    consumidor.setNit("CF");
                    consumidor.setDireccion("");
                    clienteRepo.create(consumidor);
                }
                dto.idCliente = consumidor.getIdCliente();
            }

            // Crear venta
            Venta venta = new Venta();
            venta.setIdCliente(dto.idCliente);
            venta.setFecha(new Date());
            venta.setTotal(BigDecimal.valueOf(dto.total));
            ventaRepo.create(venta);

            // Crear detalles de venta
            for (ProductoDTO p : dto.productos) {
                if (p.idProducto == null || p.cantidad == null || p.precioUnitario == null) {
                    continue; // ignorar productos incompletos
                }
                DetalleVenta detalle = new DetalleVenta();
                detalle.setIdVenta(venta.getIdVenta());
                detalle.setIdProducto(p.idProducto);
                detalle.setCantidad(p.cantidad);
                detalle.setPrecioUnitario(BigDecimal.valueOf(p.precioUnitario));
                detalle.setSubtotal(BigDecimal.valueOf(p.cantidad * p.precioUnitario));
                detalleRepo.create(detalle);
            }

            // Crear factura
            Factura factura = new Factura();
            factura.setIdVenta(venta.getIdVenta());
            factura.setTotal(BigDecimal.valueOf(dto.total));
            facturaRepo.create(factura);

            json.put("Estado", 1);
            json.put("Mensaje", "Factura y venta creadas exitosamente");
            return Response.ok().entity(json).build();

        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error al crear Factura: " + e.getMessage());
            e.printStackTrace(); // ayuda a depurar
            return Response.serverError().entity(json).build();
        }
    }

    @GET
    public Response getAllFacturas() {
        JSONObject json = new JSONObject();
        try {
            List<Factura> facturas = facturaRepo.listarTodos();
            ObjectMapper mapper = new ObjectMapper();
            String jsonArray = mapper.writeValueAsString(facturas);
            JSONArray array = (JSONArray) new JSONParser().parse(jsonArray);

            json.put("Estado", 1);
            json.put("Mensaje", "Consulta exitosa");
            json.put("Facturas", array);
            return Response.ok().entity(json).build();
        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error en la consulta");
            return Response.serverError().entity(json).build();
        }
    }

    @GET
    @Path("{id}")
    public Response getFacturaById(@PathParam("id") int id) {
        JSONObject json = new JSONObject();
        try {
            Factura factura = facturaRepo.findById(id);
            if (factura == null) {
                json.put("Estado", 0);
                json.put("Mensaje", "Factura no encontrada");
                return Response.status(Response.Status.NOT_FOUND).entity(json).build();
            }
            json.put("Estado", 1);
            json.put("Mensaje", "Consulta exitosa");
            json.put("Factura", factura);
            return Response.ok().entity(json).build();
        } catch (Exception e) {
            json.put("Estado", 0);
            json.put("Mensaje", "Error en la consulta");
            return Response.serverError().entity(json).build();
        }
    }
}
