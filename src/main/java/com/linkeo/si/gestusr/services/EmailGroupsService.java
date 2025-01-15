package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailGroups;
import org.hibernate.Criteria;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.Criterion;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

@Repository
public class EmailGroupsService extends GenericDAO<EmailGroups> {
    @Autowired
    public EmailGroupsService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(EmailGroups.class);
    }

    public EmailGroups findById(Integer id) {
        return (EmailGroups) getSession().createCriteria(EmailGroups.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }

    public EmailGroups findByJobAndBureau(Long jobId, Integer bureauId) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(EmailGroups.class);
        Criterion criteriaJob = Restrictions.eq("id_job", jobId.intValue());
        Criterion criteriaBureau = Restrictions.eq("id_bureau", bureauId);
        return (EmailGroups) criteria.add(Restrictions.and(criteriaJob, criteriaBureau))
                .uniqueResult();
    }

    public EmailGroups findByBureau(Integer bureauId) {
        Session session = getSession();
        Criterion criteriaJob = Restrictions.sqlRestriction("id_job is null");
        Criteria criteria = session.createCriteria(EmailGroups.class);
        Criterion criteriaBureau = Restrictions.eq("id_bureau", bureauId);
        return (EmailGroups) criteria.add(Restrictions.and(criteriaJob, criteriaBureau))
                .uniqueResult();
    }

    public EmailGroups findByZone(Integer zoneId) {
        Session session = getSession();
        Criterion criteriaJob = Restrictions.sqlRestriction("id_job is null");
        Criteria criteria = session.createCriteria(EmailGroups.class);
        Criterion criteriaBureau = Restrictions.eq("id_zone", zoneId);
        return (EmailGroups) criteria.add(Restrictions.and(criteriaJob, criteriaBureau))
                .uniqueResult();
    }

    public EmailGroups findByJobAndZone(Long jobId, Integer zoneId) {
        Session session = getSession();
        Criteria criteria = session.createCriteria(EmailGroups.class);
        Criterion criteriaJob = Restrictions.eq("id_job", jobId.intValue());
        Criterion criteriaBureau = Restrictions.eq("id_zone", zoneId);
        return (EmailGroups) criteria.add(Restrictions.and(criteriaJob, criteriaBureau))
                .uniqueResult();
    }
}
