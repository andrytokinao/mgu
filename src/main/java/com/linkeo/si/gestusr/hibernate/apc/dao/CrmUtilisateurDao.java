package com.linkeo.si.gestusr.hibernate.apc.dao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 22/05/2015.
 */
@Repository
public class CrmUtilisateurDao extends GenericDAO<CrmUtilisateur>{
    @Override
    protected void customInitDao() {
        setPersistentClass(CrmUtilisateur.class);
    }

}
