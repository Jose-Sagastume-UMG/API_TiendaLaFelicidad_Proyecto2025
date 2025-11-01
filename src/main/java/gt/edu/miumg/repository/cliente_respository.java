package gt.edu.miumg.repository;

import gt.edu.miumg.model.Cliente;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.transaction.Transactional;

@RequestScoped
public class cliente_respository implements PanacheRepository<Cliente> {

    @Transactional
    public void create(Cliente nuevoCliente) {
        this.persist(nuevoCliente);
        this.flush(); 
    }

    public List<Cliente> findCliente() {
        return listAll(); 
    }

    public Cliente findById(Integer id) {
        return find("idCliente", id).firstResult(); 
    }

    @Transactional
    public void updateCliente(Cliente clienteActualizado) {
        getEntityManager().merge(clienteActualizado);
    }

    
    public Cliente findByNit(String nit) {
        List<Cliente> resultados = list("nit", nit);
        if (resultados.isEmpty()) {
            return null;
        } else {
            return resultados.get(0);
        }
    }
}
