package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.apc.entities.CrmMappingDptZone;
import com.linkeo.si.gestusr.hibernate.apc.entities.Departement;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class DepartementDao extends GenericDAO<Departement> {

    @Autowired
    public DepartementDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryApc") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Departement.class);
    }

    public Departement findById(Integer id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Departement instance with id: " + id);
        }
        try {
            return (Departement) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.apc.entities.Departement", id);
        } catch (Exception re) {
            log.error("findById failed ", re);
            return null;
        }
    }

    public List<Departement> findByIds(List<CrmMappingDptZone> crmMappingDptZones) {
        List<Departement> listDepartements = new ArrayList<Departement>();
        if (!crmMappingDptZones.isEmpty()) {
            for (CrmMappingDptZone crmMappingDptZone : crmMappingDptZones) {
                if (crmMappingDptZone.getIdDepartement() != null && crmMappingDptZone.getCodeDepartement() != null) {
                    Departement departement = this.findById(crmMappingDptZone.getIdDepartement());
                    if (departement != null) {
                        listDepartements.add(departement);
                    }
                }
            }
        }
        return listDepartements;
    }

    public Departement findByCodeDepartement(String codeDepartement) {
        return (Departement) getSession().createCriteria(Departement.class)
                .add(Restrictions.eq("codeDepartement", codeDepartement))
                .setMaxResults(1).uniqueResult();
    }
}
