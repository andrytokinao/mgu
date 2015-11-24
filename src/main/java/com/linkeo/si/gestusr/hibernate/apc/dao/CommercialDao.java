package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */

@Repository
public class CommercialDao extends GenericDAO<Commercial> {

    public CommercialDao() {

    }

    @Autowired
    public CommercialDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Commercial.class);
    }


    public Commercial findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Commercial instance with id: " + id);
        }
        try {
            return (Commercial) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Commercial", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public void update(Commercial commercial) {
        try {
            getHibernateTemplate().update(commercial);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public List<Commercial> findCDSForZone(Integer zoneID) {
        String additionalCond = "id_role_commercial = 3";
        String query = queryForFindByProperty("zone", zoneID, additionalCond);
        return getHibernateTemplate().find(query);
    }

    public List<Commercial> findAllCDS() {
        String query = queryForFindByProperty("commercialRole", 3);
        return getHibernateTemplate().find(query);
    }
}
