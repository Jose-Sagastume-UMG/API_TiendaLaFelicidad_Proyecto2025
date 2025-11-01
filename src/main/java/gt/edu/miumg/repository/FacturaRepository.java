package gt.edu.miumg.repository;

import gt.edu.miumg.model.Factura;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.panache.common.Sort;
import javax.enterprise.context.RequestScoped;
import javax.transaction.Transactional;
import java.util.List;

@RequestScoped
public class FacturaRepository implements PanacheRepository<Factura> {

    @Transactional
    public void create(Factura factura) {
        this.persist(factura);
    }

    public List<Factura> listarTodos() {
        return listAll(Sort.by("idFactura"));
    }

    public Factura findById(Integer id) {
        return find("idFactura", id).firstResult();
    }

    @Transactional
    public void update(Factura facturaActualizada) {
        try {
            getEntityManager().merge(facturaActualizada);
        } catch(Exception e) {
            System.out.println("Error al actualizar -> " + e);
            throw e;
        }
    }
}
