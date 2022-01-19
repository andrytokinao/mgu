package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import org.apache.commons.lang.StringUtils;
import org.hibernate.Query;
import org.hibernate.SessionFactory;
import org.hibernate.classic.Session;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by wfarhat on 18/05/2015.
 */
@Transactional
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
        List<Commercial> res = getHibernateTemplate().getSessionFactory().getCurrentSession()
                .createQuery("select distinct c from Bureau b , Commercial c where b.zone = :zone and b.idResponsable = c.idCommercial ")
                .setParameter("zone", zoneID)
                .list();
        if (res == null || res.isEmpty()) {
            String additionalCond = "id_role_commercial in (3, 7) and  date_depart IS NULL";
            String query = queryForFindByProperty("zone", zoneID, additionalCond);
            res = getHibernateTemplate().find(query);
        }
        return res;
    }

    public List<Commercial> findCDZForZone(Integer zoneID) {
        List<Commercial> res = getHibernateTemplate().getSessionFactory().getCurrentSession()
                .createQuery("select distinct c from Zone z, Commercial c where z.idZone = :zone  and z.idResponsable = c.idCommercial ")
                .setParameter("zone", zoneID)
                .list();
        if (res == null || res.isEmpty()) {
            String additionalCond = "id_role_commercial = 2 and  date_depart IS NULL";
            String query = queryForFindByProperty("zone", zoneID, additionalCond);
            res = getHibernateTemplate().find(query);
        }
        return res;
    }

    public Commercial findOfficeManagerForZone(Integer zoneID) {
        return (Commercial) getSession().createCriteria(Commercial.class)
                .add(Restrictions.eq("commercialRole", 5))
                .add(Restrictions.eq("zone", zoneID))
                .setMaxResults(1).uniqueResult();
    }

    public List<Commercial> findAllCDS() {
        List<Commercial> res = getHibernateTemplate().getSessionFactory().getCurrentSession()
                .createQuery("select distinct c from Bureau b , Commercial c where b.idResponsable = c.idCommercial or c.commercialRole in (3,7) ")
                .list();
        if (res == null || res.isEmpty()) {
            String additionalCond = "date_depart IS NULL";
            String query = queryForFindByProperty("commercialRole", 3, additionalCond);
            res = getHibernateTemplate().find(query);
        }
        return res;
    }

    public List<Commercial> findAllCDZ() {
        List<Commercial> res = getHibernateTemplate().getSessionFactory().getCurrentSession()
                .createQuery("select distinct c from Zone z, Commercial c where z.idResponsable = c.idCommercial or c.commercialRole = 2 ")
                .list();
        if (res == null || res.isEmpty()) {
            String additionalCond = "date_depart IS NULL";
            String query = queryForFindByProperty("commercialRole", 2, additionalCond);
            res = getHibernateTemplate().find(query);
        }
        return res;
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

        return (List<Commercial>) query1.list();
    }


    protected String queryStringForFindByPropertyIn(final String propertyName, final String additionalCondition) {
        return "from " + getPersistentClass().getSimpleName() + " " +
                "where " + propertyName + " in (:values) " +
                (StringUtils.isNotBlank(additionalCondition) ? " and " + additionalCondition : "");
    }

    @SuppressWarnings("unchecked")
    public List<Commercial> findByPropertyIn(String propertyName, List<? extends Object> values) {
        log.debug("finding " + getPersistentClass().getSimpleName() + " instance with property: " + propertyName + ", value in " + values);
        try {
            Session session = getHibernateTemplate().getSessionFactory().getCurrentSession();
            String query = queryStringForFindByPropertyIn(propertyName, getDefaultAdditionalCondition());
            return session.createQuery(query)
                    .setParameterList("values", values)
                    .list();
        } catch (RuntimeException re) {
            log.error("find by property in list failed", re);
            throw re;
        }
    }

    public Commercial findByUidCommercial(String uidCommercial) {
        return (Commercial) getSession().createCriteria(Commercial.class)
                .add(Restrictions.eq("uidCommercial", uidCommercial))
                .setMaxResults(1).uniqueResult();
    }
}
