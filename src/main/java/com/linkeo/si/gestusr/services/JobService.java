package com.linkeo.si.gestusr.services;

import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class JobService extends GenericDAO<Job> {

    @Autowired
    public JobService(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
    }

    @Autowired
    protected void initDao(@Qualifier("sessionFactory") SessionFactory sessionFactory) {
        super.setSessionFactory(sessionFactory);
        customInitDao();
    }

    @Override
    protected void customInitDao() {
        setPersistentClass(Job.class);
    }

    public Job findById(Long id) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.idEq(id))
                .uniqueResult();
    }

    public List<Job> findAllActiveJob() {
        return getSession().createCriteria(Job.class)
                .add(Restrictions.eq("jobActif", 1))
                .list();
    }

    public List<Job> findJobByOrganisation(Organisation organisation) {
        List<Job> jobList = new ArrayList<>();
        if (organisation != null) {
            jobList = getSession().createCriteria(Job.class)
                    .add(Restrictions.eq("organisation", organisation.getIdOrganisation()))
                    .list();
        }
        return jobList;
    }

    public Job findByName(String jobName) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.eq("jobName", jobName))
                .setMaxResults(1).uniqueResult();
    }

    public Job findByLabel(String jobLabel) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.eq("labelJob", jobLabel))
                .setMaxResults(1).uniqueResult();
    }

    public Job findByLdapId(String ldapId) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.like("intituleJobLdap", ldapId, MatchMode.ANYWHERE))
                .setMaxResults(1).uniqueResult();
    }

    public Job findByRole(Integer role) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.eq("idRole", role))
                .setMaxResults(1).uniqueResult();
    }

    public Job getJobAbove(Job job) {
        Long idJobAbove = job.getIdJob();
        return this.findById(idJobAbove);
    }

    public List<Job> getAllSubJob() {
        List<Job> jobList = this.findAllActiveJob();
        List<Job> allSubJob = new ArrayList<>();
        for (Job job : jobList) {
            if (job.getAbove() != null) {
                allSubJob.add(job);
            }
        }
        return allSubJob;
    }

    public List<Job> getSubJob(Job jobs) {
        List<Job> subJob = new ArrayList<>();
        List<Job> allSubJob = getAllSubJob();
        for (Job job : allSubJob) {
            if (jobs.getIdJob().equals(job.getAbove())) {
                subJob.add(job);
            }
        }
        return subJob;
    }

}
