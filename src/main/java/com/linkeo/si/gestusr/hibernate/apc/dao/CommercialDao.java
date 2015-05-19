package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.hibernate.SessionFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 18/05/2015.
 */

public class CommercialDao extends GenericDAO<Commercial> {

    @Override
    protected void customInitDao() {
        setPersistentClass(Commercial.class);
    }

    public Commercial findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Blog instance with id: " + id);
        }
        try {
            return (Commercial) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Commercial", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }
}
