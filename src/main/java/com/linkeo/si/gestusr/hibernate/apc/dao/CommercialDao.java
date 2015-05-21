package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */

@Repository
public class CommercialDao extends GenericDAO<Commercial> {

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

    public void add(Commercial commercial) {
        try {
            getHibernateTemplate().save(commercial);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

}
