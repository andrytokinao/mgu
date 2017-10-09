package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 02/06/2015.
 */

@Repository
public class BureauDao extends GenericDAO<Bureau> {

    @Autowired
    public BureauDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Bureau.class);
    }

    public Bureau findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Bureau instance with id: " + id);
        }
        try {
            return (Bureau) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Bureau", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }
}
