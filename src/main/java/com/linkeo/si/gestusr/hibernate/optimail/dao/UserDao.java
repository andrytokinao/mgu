package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.User;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

@Repository
public class UserDao extends GenericDAO<User> {
    @Autowired
    public UserDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(User.class);
    }

    public User findById(Long id) {
        if (log.isDebugEnabled()) {
            log.debug("getting User instance with id: " + id);
        }
        try {
            return (User) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.optimail.entities.User", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public void update(User user) {
        try {
            getHibernateTemplate().update(user);
        } catch (DataAccessException re) {
            log.error("Update failed", re);
            throw re;
        }
    }
}
