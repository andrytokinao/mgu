package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.LdapMembers;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Repository
public class LdapMembersService extends GenericDAO<LdapMembers> {
    @Autowired
    public LdapMembersService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(LdapMembers.class);
    }

    public LdapMembers findByJobAndZone(Long idJob, Integer idZone) {
        return (LdapMembers) getSession().createCriteria(LdapMembers.class)
                .add(Restrictions.eq("idJob", idJob))
                .add(Restrictions.eq("idZone", idZone))
                .setMaxResults(1).uniqueResult();
    }
}