package com.linkeo.si.gestusr.hibernate.optimail.dao;

import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailGroups;
import org.hibernate.SQLQuery;
import org.hibernate.Session;
import org.hibernate.criterion.Restrictions;
import org.springframework.stereotype.Repository;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Repository
public class EmailGroupsDAO extends GenericDAO<EmailGroups> {

    public EmailGroupsDAO(){}

    @Autowired
    public EmailGroupsDAO(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected final void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(EmailGroups.class);
    }

    @Transactional
    public List<Integer> getIdsEmailGroupsByIdJob(Long idJob) {
        String query = "SELECT eg.id_email_groups FROM email_groups eg LEFT JOIN job j ON j.id_job = eg.id_job WHERE j.id_job = :idJob";
        Session session = getSession();
        SQLQuery sqlQuery = session.createSQLQuery(query);
        sqlQuery.setParameter("idJob", idJob);
        List<Integer> result = sqlQuery.list();
        return result;
    }

    public EmailGroups findById(Long idEmailGroup) {
        return (EmailGroups) getSession().createCriteria(EmailGroups.class)
                .add(Restrictions.idEq(idEmailGroup))
                .uniqueResult();
    }

    public List<EmailGroups> getEmailGroupsByIdJob(Long idJob){
        List<Integer> idsEmailGroupsByIdJob = getIdsEmailGroupsByIdJob(idJob);
        List<EmailGroups> emailGroups = new ArrayList<>();
        for(Integer idEmailGroup : idsEmailGroupsByIdJob){
            EmailGroups emailGroup = findById(idEmailGroup.longValue());
            emailGroups.add(emailGroup);
        }
        return emailGroups;
    }
}
