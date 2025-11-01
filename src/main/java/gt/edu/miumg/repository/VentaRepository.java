package gt.edu.miumg.repository;

import gt.edu.miumg.model.Venta;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.persistence.Query;
import javax.transaction.Transactional;

@RequestScoped
public class VentaRepository implements PanacheRepository<Venta> {

    @Transactional
    public void create(Venta venta) {
        this.persist(venta);
    }

    public List<Venta> findAllVentas() {
        try {
            Query q = getEntityManager().createQuery("SELECT v FROM Venta v ORDER BY v.idVenta ASC");
            return q.getResultList();
        } catch (Exception e) {
            System.out.println("Error -> " + e);
            return null;
        }
    }

    public Venta findById(Integer id) {
        try {
            return getEntityManager().find(Venta.class, id);
        } catch(Exception e) {
            System.out.println("Error findById -> " + e);
            return null;
        }
    }

    @Transactional
    public void updateVenta(Venta ventaActualizada) {
        try {
            getEntityManager().merge(ventaActualizada);
        } catch(Exception e) {
            System.out.println("Error al actualizar -> " + e);
            throw e;
        }
    }
}
