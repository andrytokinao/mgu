package com.linkeo.si.gestusr.hibernate.apc.dao;

        import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
        import org.springframework.dao.DataAccessException;
        import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 08/06/2015.
 */
@Repository
public class OrganisationDao extends GenericDAO<Organisation> {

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
}