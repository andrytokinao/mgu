package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 02/06/2015.
 */

@Repository
public class ZoneDao extends GenericDAO<Zone> {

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
}
