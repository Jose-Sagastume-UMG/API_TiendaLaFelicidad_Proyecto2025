/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gt.edu.miumg.repository;

import gt.edu.miumg.model.Usuario;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import java.util.List;
import javax.enterprise.context.RequestScoped;
import javax.persistence.Query;
import javax.transaction.Transactional;

/**
 *
 * @author Jose
 */
@RequestScoped
public class usuario_respository implements PanacheRepository<Usuario> {

    @Transactional

    public void create(Usuario nuevoUsuario) {
        this.persist(nuevoUsuario);
    }

    public List<Usuario> findUsuario() {
        try {
            Query q = getEntityManager().createQuery("SELECT C FROM Usuario C order by C.idUsuario asc");
            return q.getResultList();
        } catch (Exception e) {
            System.out.println("e-> " + e);
            return null;
        }
    }
    public Usuario findById(Integer id){
    try {
        return getEntityManager().find(Usuario.class, id);
    } catch(Exception e){
        System.out.println("Error en findById -> " + e);
        return null;
    }
}
 @Transactional
 public void updateUsuario(Usuario UsuarioActualizado){
 try{
   getEntityManager().merge(UsuarioActualizado);
   
 }catch(Exception e){
     System.out.println("Error al actualizar -> " + e);
        throw e;
 }
 
 }
    }
