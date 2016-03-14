package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import org.hibernate.SessionFactory;
import org.hibernate.classic.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by wfarhat on 22/05/2015.
 */
@Repository
public class CrmUtilisateurDao extends GenericDAO<CrmUtilisateur> {

    public CrmUtilisateurDao() {

    }

    @Autowired
    public CrmUtilisateurDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(CrmUtilisateur.class);
    }

    @Transactional
    public List<CrmUtilisateur> findActivesUsers() {
        String query = "SELECT t " +
                "FROM CrmUtilisateur t  " +
                "WHERE t.actif = 1";
        Session session = getHibernateTemplate().getSessionFactory().getCurrentSession();
        return session.createQuery(query).list();
    }
}
