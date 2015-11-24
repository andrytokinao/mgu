package com.linkeo.si.gestusr.hibernate.apc.dao;

import com.linkeo.si.gestusr.hibernate.GenericEntity;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.hibernate.*;
import org.springframework.beans.BeanUtils;
import org.springframework.orm.hibernate3.HibernateCallback;
import org.springframework.orm.hibernate3.support.HibernateDaoSupport;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Repository
public abstract class GenericDAO<T extends GenericEntity> extends HibernateDaoSupport {
    protected Class<T> persistentClass;

    public GenericDAO() {
        super();
    }

    /**
     * The logger.
     */
    protected final Logger log = Logger.getLogger(getClass());

    /**
     * Check dao init.
     *
     * @throws RuntimeException if DAO is not well initialized
     */
    protected final void checkDaoInit() {
        // NB: don't call getPersistantClass() here, otherwise flow will enter in an infinite mutual recursive call ;)

        if (persistentClass == null) {
            throw new RuntimeException("Please call setPersistentClass(...) in your DAO !");
        }
    }

    /* (non-Javadoc)
     * @see org.springframework.dao.support.DaoSupport#initDao()
     */
    @Override
    protected final void initDao() {
        customInitDao();
    }

    /**
     * Concrete subclasses can override this for custom initialization behavior.
     * Gets called in {@link #initDao()}.
     */
    protected void customInitDao() {
    }

    // public for easymock usage only...
    public void setPersistentClass(Class<T> type) {
        persistentClass = type;
    }

    /**
     * Gets the persistent class.
     * Checks this DAO config before doing anything.
     *
     * @return the persistent class
     * @throws RuntimeException if DAO is not well initialized
     */
    public Class<T> getPersistentClass() {
        checkDaoInit();
        return persistentClass;
    }

    public void save(T transientInstance) {
        if (transientInstance != null) {
            log.debug("saving " + transientInstance.getEntityName() + " instance");
            try {
                getHibernateTemplate().saveOrUpdate(transientInstance);
                log.debug("save " + transientInstance.getEntityName() + " instance successful with ID " + transientInstance.getEntityId());
            } catch (RuntimeException re) {
                log.error("save failed", re);
                throw re;
            }
        }
    }

    public void update(T persistentInstance) {
        if (persistentInstance != null) {
            log.debug("updating " + persistentInstance.getEntityName() + " instance with ID " + persistentInstance.getEntityId());
            try {
                getHibernateTemplate().update(persistentInstance);
                log.debug("update " + persistentInstance.getEntityName() + " instance successful");
            } catch (RuntimeException re) {
                log.error("update failed", re);
                throw re;
            }
        }
    }

    public void saveOrUpdateAll(Collection<T> transientInstances) {
        if (transientInstances != null && !transientInstances.isEmpty()) {
            log.debug("saveOrUpdate " + transientInstances.size() + " " + transientInstances.iterator().next().getEntityName() + " instances");
            try {
                getHibernateTemplate().saveOrUpdateAll(transientInstances);
            } catch (RuntimeException re) {
                log.error("saveOrUpdateAll failed", re);
                throw re;
            }
        }
    }

    public void delete(T persistentInstance) {
        if (persistentInstance != null) {
            log.debug("deleting " + persistentInstance.getEntityName() + " instance with ID " + persistentInstance.getEntityId());
            try {
                getHibernateTemplate().delete(persistentInstance);
                log.debug("delete " + persistentInstance.getEntityName() + " instance successful");
            } catch (RuntimeException re) {
                log.error("delete failed", re);
                throw re;
            }
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> findByExample(T instance) {
        if (instance != null) {
            log.debug("finding " + instance.getEntityName() + " instance by example");
            try {
                List<T> results = getHibernateTemplate().findByExample(instance);
                log.debug("find by example successful, result size: " + results.size());
                return results;
            } catch (RuntimeException re) {
                log.error("find by example failed", re);
                throw re;
            }
        }
        return null;
    }

    public String getDefaultAdditionalCondition() {
        return null;
    }

    public String queryForFindAll() {
        return queryForFindAll(getDefaultAdditionalCondition());
    }

    public String queryForFindAll(final String additionalCondition) {
        return "from " + getPersistentClass().getSimpleName() +
                (StringUtils.isNotBlank(additionalCondition) ? " where " + additionalCondition : "");
    }

    @SuppressWarnings("unchecked")
    public List<T> findAll() {
        log.debug("finding all " + getPersistentClass().getSimpleName() + " instances");
        try {
            return getHibernateTemplate().find(queryForFindAll());
        } catch (RuntimeException re) {
            log.error("find all failed", re);
            throw re;
        }
    }

    public String queryForFindByProperty(final String propertyName, final Object value) {
        return queryForFindByProperty(propertyName, value, getDefaultAdditionalCondition());
    }

    public String queryForFindByProperty(final String propertyName, final Object value, final String additionalCondition) {
        String valueAsString = null;
        if (value != null) {
            if (value instanceof Number) {
                valueAsString = value.toString();
            } else if (value instanceof String) {
                valueAsString = "'" + StringUtils.replace((String) value, "'", "''") + "'";
            }
        }
        if (valueAsString == null) {
            valueAsString = ":value"; // let the caller make the replacement
        }
        return queryStringForFindByProperty(propertyName, valueAsString, additionalCondition);
    }

    protected String queryStringForFindByProperty(final String propertyName, final String value, final String additionalCondition) {
        return "from " + getPersistentClass().getSimpleName() + " " +
                "where " + propertyName + "=" + value +
                (StringUtils.isNotBlank(additionalCondition) ? " and " + additionalCondition : "");
    }

    @SuppressWarnings("unchecked")
    public List<T> findByProperty(String propertyName, Object value) {
        log.debug("finding " + getPersistentClass().getSimpleName() + " instance with property: " + propertyName + ", value: " + value);
        try {
            String query = queryForFindByProperty(propertyName, value);
            List<T> res;
            if (StringUtils.contains(query, ":value")) {
                res = getHibernateTemplate().findByNamedParam(query, "value", value);
            } else {
                res = getHibernateTemplate().find(query);
            }
            return res;
        } catch (RuntimeException re) {
            log.error("find by property name failed", re);
            throw re;
        }
    }

    public boolean existsByProperty(String propertyName, Object value) {
        log.debug("checks whether " + getPersistentClass().getSimpleName() + " instance with property: " + propertyName + ", value: " + value + " exists or not");
        try {
            String queryStr = "select count(*) " + queryForFindByProperty(propertyName, value);
            Long res;
            SessionFactory sessionFactory = getHibernateTemplate().getSessionFactory();
            Session session = sessionFactory.openSession();
            Query query = session.createQuery(queryStr);
            if (StringUtils.contains(queryStr, ":value")) {
                res = (Long) query.setParameter("value", value).uniqueResult();
            } else {
                res = (Long) query.uniqueResult();
            }
            session.close();
            return res != null && res > 0;
        } catch (RuntimeException re) {
            log.error("exists by property name failed", re);
            throw re;
        }
    }


    @SuppressWarnings("unchecked")
    public T merge(T detachedInstance) {
        if (detachedInstance != null) {
            log.debug("merging " + detachedInstance.getEntityName() + " instance");
            try {
                T result = (T) getHibernateTemplate().merge(detachedInstance);
                log.debug("merge " + detachedInstance.getEntityName() + " instance successful");
                return result;
            } catch (RuntimeException re) {
                log.error("merge failed", re);
                throw re;
            }
        }
        return null;
    }

    public void attachDirty(T instance) {
        if (instance != null) {
            log.debug("attaching dirty " + instance.getEntityName() + " instance");
            try {
                getHibernateTemplate().saveOrUpdate(instance);
                log.debug("attach " + instance.getEntityName() + " instance successful");
            } catch (RuntimeException re) {
                log.error("attach failed", re);
                throw re;
            }
        }
    }

    public void attachClean(T instance) {
        if (instance != null) {
            log.debug("attaching clean " + instance.getEntityName() + " instance");
            try {
                getHibernateTemplate().lock(instance, LockMode.NONE);
                log.debug("attach " + instance.getEntityName() + " instance successful");
            } catch (RuntimeException re) {
                log.error("attach failed", re);
                throw re;
            }
        }
    }

    @SuppressWarnings("rawtypes")
    public List find(final String query, final Object[] params) {
        return find(query, params, 0, 0);
    }

    @SuppressWarnings("rawtypes")
    public List find(final String query, final Object[] params, final int start, final int limit) {
        if (log.isTraceEnabled()) {
            log.trace("finding by query, from start:" + start + ", with limit:" + limit + ", query:" + query);
        }
        try {
            return getHibernateTemplate().executeFind(new HibernateCallback() {
                public Object doInHibernate(Session session) throws HibernateException {
                    Query q = session.createQuery(query);
                    if (params != null && params.length > 0) {
                        for (int i = 0; i < params.length; i++) {
                            q.setParameter(i, params[i]);
                        }
                    }
                    q.setFirstResult(start);
                    if (limit > 0)
                        q.setMaxResults(limit);
                    return q.list();
                }
            });
        } catch (RuntimeException re) {
            log.error("find failed for query: " + query, re);
            throw re;
        }
    }

    public Long countByQuery(final String query) {
        try {
            return (Long) getHibernateTemplate().executeFind(new HibernateCallback() {
                public Object doInHibernate(Session session) throws HibernateException {
                    String effectiveQuery = StringUtils.trim(query);
                    // if query will always return 0, don't executy it.
                    if (StringUtils.endsWithIgnoreCase(effectiveQuery, " where 0")) {
                        log.debug("Query will return nothing. Skipping execution.");
                        List<Long> res = new ArrayList<Long>(1);
                        res.add(0L);
                        return res;
                    }
                    int index = StringUtils.indexOf(effectiveQuery, "from ");
                    if (index > 0) {
                        effectiveQuery = StringUtils.mid(effectiveQuery, index, effectiveQuery.length());
                    }
                    effectiveQuery = "select count(*) " + effectiveQuery;
                    //log.debug("Query: " + effectiveQuery);
                    return session.createQuery(effectiveQuery).list();
                }
            }).get(0);
        } catch (RuntimeException re) {
            log.error("countByQuery failed", re);
            throw re;
        }
    }

    /**
     * copy properties from a src bean to a target bean ignoring some
     * FIXME : this utility method should probably fit better somewhere else
     *
     * @param src
     * @param target
     * @param ignoredProperties
     */
    protected static void copyProperties(Object src, Object target, String... ignoredProperties) {
        BeanUtils.copyProperties(src, target, ignoredProperties);
    }


}
