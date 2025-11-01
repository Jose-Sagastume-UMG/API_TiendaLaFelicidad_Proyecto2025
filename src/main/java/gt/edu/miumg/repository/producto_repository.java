
package gt.edu.miumg.repository;
import gt.edu.miumg.model.Producto;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.persistence.Query;
import javax.transaction.Transactional;

/**
 *
 * @author Tecno
 */


@RequestScoped
public class producto_repository implements PanacheRepository<Producto>{
    @Transactional
 public void create(Producto nuevoProducto){
 this.persist(nuevoProducto);
 }
    
 public List<Producto> findProducto(){
     try{
     Query q=getEntityManager().createQuery("SELECT P FROM Producto P order by P.idProducto asc");
       return q.getResultList();
     }catch(Exception e){
     System.out.println("e-> "+e);
     return null;
     
     }
 }
  public Producto findById(Integer id){
    try {
        return getEntityManager().find(Producto.class, id);
    } catch(Exception e){
        System.out.println("Error en findById -> " + e);
        return null;
    }
  }
   @Transactional
 public void updateProducto(Producto productoActualizado){
 try{
   getEntityManager().merge(productoActualizado);
   
 }catch(Exception e){
     System.out.println("Error al actualizar -> " + e);
        throw e;
 }
 
 }
}

