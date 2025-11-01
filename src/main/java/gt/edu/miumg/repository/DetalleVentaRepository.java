package gt.edu.miumg.repository;

import gt.edu.miumg.model.DetalleVenta;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import javax.enterprise.context.RequestScoped;
import javax.transaction.Transactional;
import java.util.List;

@RequestScoped
public class DetalleVentaRepository implements PanacheRepository<DetalleVenta> {

    @Transactional
    public void create(DetalleVenta detalle) {
        this.persist(detalle);
    }

    
    public List<DetalleVenta> listarTodos() {
        return listAll(Sort.by("idDetalleVenta"));
    }

    public DetalleVenta findById(Integer id) {
        return find("idDetalleVenta", id).firstResult();
    }

    @Transactional
    public void update(DetalleVenta detalleActualizado) {
        try {
            getEntityManager().merge(detalleActualizado);
        } catch(Exception e) {
            System.out.println("Error al actualizar -> " + e);
            throw e;
        }
    }
}
