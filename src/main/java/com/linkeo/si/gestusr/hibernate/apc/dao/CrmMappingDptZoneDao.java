package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.CrmMappingDptZone;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by freich on 14/06/2018.
 */
@Transactional
@Repository
public class CrmMappingDptZoneDao extends GenericDAO<CrmMappingDptZone> {

    public CrmMappingDptZoneDao() {

    }

    @Autowired
    public CrmMappingDptZoneDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(CrmMappingDptZone.class);
    }

    public CrmMappingDptZone findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting CrmMappingDptZone instance with id: " + id);
        }
        try {
            return (CrmMappingDptZone) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.CrmMappingDptZone", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public List<CrmMappingDptZone> findAllByNullZoneOrNullCodeDepartement() {
        log.debug("finding all CrmMappingDptZone instances, without null zone or codeDepartement");
        try {
            return getHibernateTemplate().find(queryForFindAll("(codeDepartement is not null and zone is not null)"));
        } catch (RuntimeException re) {
            log.error("findAllByNullZoneOrNullCodeDepartement failed", re);
            throw re;
        }
    }

    public void delete(Integer id) {
        if (id != null) {
            log.debug("deleting CrmMappingDptZone instance with ID " + id);
            try {
                getHibernateTemplate().delete(findById(id));
                log.debug("delete CrmMappingDptZone#" + id + " instance successful");
            } catch (RuntimeException re) {
                log.error("delete failed", re);
                throw re;
            }
        }
    }
}
