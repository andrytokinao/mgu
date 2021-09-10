package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Pays;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

@Repository
public class PaysDao extends GenericDAO<Pays> {

    @Autowired
    public PaysDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Pays.class);
    }

    public Pays findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Pays instance with id: " + id);
        }
        try {
            return (Pays) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Pays", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public Pays findByCodeAlpha(String codeAlpha) {
        return (Pays) getSession().createCriteria(Pays.class)
                .add(Restrictions.eq("codeAlpha2", codeAlpha))
                .setMaxResults(1).uniqueResult();
    }
}
