package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.optimail.entities.Groups;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Repository;

@Repository
public class GroupsDao extends GenericDAO<Groups> {
    @Autowired
    public GroupsDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactoryOptimail") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Groups.class);
    }

    public Groups findById(Long id) {
        if (log.isDebugEnabled()) {
            log.debug("getting Groups instance with id: " + id);
        }
        try {
            return (Groups) getHibernateTemplate().get("com.linkeo.si.gestusr.hibernate.optimail.entities.Groups", id);
        } catch (DataAccessException re) {
            log.error("findById failed", re);
            throw re;
        }
    }

    public String getStringByIds(String groupIds) {
        StringBuilder groupList = new StringBuilder();
        if (StringUtils.isNotBlank(groupIds)) {
            String[] ids = StringUtils.split(groupIds, ",");
            for (String groupId : ids) {
                Groups group = findById(Long.parseLong(groupId));
                if (group != null) {
                    groupList.append("#" + groupId);
                    groupList.append(" ");
                    groupList.append("- " + group.getDescription());
                    groupList.append(", ");
                }
            }
            groupList.setLength(Math.max(groupList.length() - 2, 0));
        }
        return groupList.toString();
    }

}
