package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailUser;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Repository
public class EmailUserService extends GenericDAO<EmailUser> {
    @Autowired
    public EmailUserService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    public EmailUser findById(Long id) {
        return (EmailUser) getSession().createCriteria(EmailUser.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }
}
