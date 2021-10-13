package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.VirtualAlias;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Repository
public class VirtualAliasDao extends GenericDAO<VirtualAlias> {
    @Autowired
    public VirtualAliasDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(VirtualAlias.class);
    }
}
