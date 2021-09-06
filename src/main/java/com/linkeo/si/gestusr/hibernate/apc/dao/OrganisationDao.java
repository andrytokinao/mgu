package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.List;

/**
 * Created by wfarhat on 08/06/2015.
 */
@Repository
public class OrganisationDao extends GenericDAO<Organisation> {
    public static String[] MANAGED_ORGANISATIONS = {"Canada", "France", "USA"};

    @Autowired
    public OrganisationDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Organisation.class);
    }

    public Organisation findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Organisation instance with id: " + id);
        }
        try {
            return (Organisation) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Organisation", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public List<Organisation> findAllCAFR() {
        return getSession().createCriteria(Organisation.class)
                .add(Restrictions.in("nomOrganisation", Arrays.asList(MANAGED_ORGANISATIONS)))
                .list();
    }
    
}