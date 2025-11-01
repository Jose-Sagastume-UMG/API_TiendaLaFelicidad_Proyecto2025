/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gt.edu.miumg.repository;

import gt.edu.miumg.model.Rol;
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
public class rol_respository implements PanacheRepository<Rol> {
    
    @Transactional
    
    
  public List<Rol> findRol(){
     try{
     Query q=getEntityManager().createQuery("SELECT C FROM Rol C order by C.idRol asc");
       return q.getResultList();
     }catch(Exception e){
     System.out.println("e-> "+e);
     return null;
     
     }
 }
}
