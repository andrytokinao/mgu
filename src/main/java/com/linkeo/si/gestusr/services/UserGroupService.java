package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserGroupService extends GenericDAO<UserGroup> {

    @Autowired
    public UserGroupService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(UserGroup.class);
    }

    public UserGroup findById(Integer id) {
        return (UserGroup) getSession().createCriteria(UserGroup.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }

    public List<UserGroup> findByPays(String pays) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(UserGroup.class);
        criteria.add(Restrictions.eq("pays", pays))
                .add(Restrictions.eq("actif", 1))
                .addOrder(Order.asc("nom"));
        return (List<UserGroup>) criteria.list();
    }

    public List<UserGroup> findAllActiveUserGroup() {
        return getSession().createCriteria(UserGroup.class)
                .add(Restrictions.eq("actif", 1))
                .addOrder(Order.asc("nom"))
                .list();
    }

}
