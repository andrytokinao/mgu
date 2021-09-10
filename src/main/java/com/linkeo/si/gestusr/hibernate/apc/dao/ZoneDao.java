package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by wfarhat on 02/06/2015.
 */

@Repository
public class ZoneDao extends GenericDAO<Zone> {
    @Autowired
    public ZoneDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Zone.class);
    }

    public Zone findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Zone instance with id: " + id);
        }
        try {
            return (Zone) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Zone", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public Zone findByIntituleZone(String intituleZone) {
        return (Zone) getSession().createCriteria(Zone.class)
                .add(Restrictions.eq("intituleZoneCommercial", intituleZone))
                .setMaxResults(1).uniqueResult();
    }

    public List<Zone> findByOrganisationsIds(String organisationsId) {
        List<Zone> zones = new ArrayList<>();
        if (StringUtils.isNotEmpty(organisationsId)) {
            String[] ids = StringUtils.split(organisationsId, ",");
            List<Integer> organisationsIds = new ArrayList<>();
            for (String id : ids) {
                organisationsIds.add(Integer.parseInt(id));
            }
            zones = getSession().createCriteria(Zone.class)
                    .add(Restrictions.in("orgznisationId", organisationsIds)).list();
        }
        return zones;
    }
}
