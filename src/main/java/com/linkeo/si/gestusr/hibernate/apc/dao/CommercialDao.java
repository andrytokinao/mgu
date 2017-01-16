package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.hibernate.classic.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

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
        String additionalCond = "id_role_commercial = 3 and  date_depart IS NULL";
        String query = queryForFindByProperty("zone", zoneID, additionalCond);
        return getHibernateTemplate().find(query);
    }

    public List<Commercial> findCDZForZone(Integer zoneID) {
        String additionalCond = "id_role_commercial = 2 and  date_depart IS NULL";
        String query = queryForFindByProperty("zone", zoneID, additionalCond);
        return getHibernateTemplate().find(query);
    }

    public List<Commercial> findAllCDS() {
        String additionalCond = "date_depart IS NULL";
        String query = queryForFindByProperty("commercialRole", 3, additionalCond);
        return getHibernateTemplate().find(query);
    }

    public List<Commercial> findAllCDZ() {
        String additionalCond = "date_depart IS NULL";
        String query = queryForFindByProperty("commercialRole", 2, additionalCond);
        return getHibernateTemplate().find(query);
    }

    @Transactional
    public List<Commercial> findByRoleAndZone(Integer idRole, Integer idZone) {

        Query query1;
        Session session = getHibernateTemplate().getSessionFactory().getCurrentSession();
        if (idRole == null) {
            //Cas DIRCOM, pas de role
            String query = "SELECT t " +
                    "FROM Commercial t  " +
                    "WHERE t.commercialRole = NULL AND t.zone = :idZone";
            query1 = session.createQuery(query);
            query1.setParameter("idZone", idZone);
        } else {
            String query = "SELECT t " +
                    "FROM Commercial t  " +
                    "WHERE t.commercialRole = :idRole AND t.zone = :idZone";
            query1 = session.createQuery(query);
            query1.setParameter("idRole", idRole);
            query1.setParameter("idZone", idZone);
        }

        List<Commercial> list = query1.list();

        return list;
    }
}
