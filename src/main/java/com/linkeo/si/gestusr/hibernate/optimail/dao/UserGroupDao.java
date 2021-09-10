package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.UserGroup;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.List;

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
        List<UserGroup> userGroups = findByUser(idUser);
        for (UserGroup userGroup : userGroups) {
            log.info("Remove " + idUser + " from Groups " + userGroup);
            delete(userGroup);
        }
    }

    public void saveUserGroups(Integer userId, String groupIds) {
        if (StringUtils.isNotEmpty(groupIds)) {
            String[] ids = StringUtils.split(groupIds, ",");
            for (String groupId : ids) {
                log.info("Save " + userId + " in Groups " + ids);
                save(new UserGroup(userId, Integer.parseInt(groupId)));
            }
        }
    }
}
