package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.UserGroup;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SQLQuery;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Repository
public class UserGroupDao extends GenericDAO<UserGroup> {
    @Autowired
    public UserGroupDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(UserGroup.class);
    }

    public List<UserGroup> findByUser(Integer idUser) {
        return getSession().createCriteria(UserGroup.class)
                .add(Restrictions.eq("idUser", idUser))
                .list();
    }

    public void removeUserFromAllGroups(Integer idUser) {
        if (idUser != null) {
            log.info("Remove " + idUser + " from Groups Optimail");
            String query = "Delete from User_Group where id_user = :id_user";
            SQLQuery sqlQuery = getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(query);
            sqlQuery.setInteger("id_user", idUser);
            sqlQuery.executeUpdate();
        }
    }

    @Transactional
    public void saveUserGroups(Integer userId, String groupIds) {
        if (StringUtils.isNotEmpty(groupIds)) {
            try {
                String[] ids = StringUtils.split(groupIds, ",");
                for (String groupId : ids) {
                    log.info("Save " + userId + " in Groups " + ids);
                    String query = "INSERT INTO User_Group (id_user, id_group) VALUES ( :id_user, :id_group)";
                    SQLQuery sqlQuery = getHibernateTemplate().getSessionFactory().getCurrentSession().createSQLQuery(query);
                    sqlQuery.setInteger("id_user", userId);
                    sqlQuery.setInteger("id_group", Integer.parseInt(groupId));
                    sqlQuery.executeUpdate();
                }
            } catch (Exception exc) {
                log.error("Error while adding #User " + userId + " to Group optimail");
                throw exc;
            }
        }
    }

    public UserGroupDao() {
    }
}
