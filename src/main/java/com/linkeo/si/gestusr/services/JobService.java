package com.linkeo.si.gestusr.services;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.gestusr.hibernate.apc.dao.GenericDAO;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.LdapMembers;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang.StringUtils;
import org.hibernate.SessionFactory;
import org.hibernate.criterion.MatchMode;
import org.hibernate.criterion.Order;
import org.hibernate.criterion.Restrictions;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class JobService extends GenericDAO<Job> {

    @Autowired
    UserGroupService userGroupService;

    @Autowired
    LdapMembersService ldapMembersService;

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
                .addOrder(Order.asc("labelJob"))
                .list();
    }

    public Job findByLdapIdInActiveJobs(String ldapId) {
        List<Job> jobs = findAll();
        for( Job job : jobs) {
            if (StringUtils.equalsIgnoreCase(job.getIntituleJobLdap(), ldapId)) {
                return job;
            }
        }
        return null;
    }

    public List<Job> findJobByUserGroup(UserGroup userGroup) {
        List<Job> jobList = new ArrayList<>();
        if (userGroup != null) {
            jobList = getSession().createCriteria(Job.class)
                    .add(Restrictions.eq("idUserGroupe", userGroup.getIduserGroupe()))
                    .add(Restrictions.eq("jobActif", 1))
                    .addOrder(Order.asc("labelJob"))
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

    public Job findByJobMemberLdap(String jobMemberLdap) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.ilike("jobMemberLdap", jobMemberLdap, MatchMode.ANYWHERE))
                .setMaxResults(1).uniqueResult();
    }

    public List<Job> findByLdapId(String ldapId, String pays) {
        List<Job> jobList = findAllByLdapId(ldapId);
        List<Job> jobSort = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(jobList)) {
            for (Job job : jobList) {
                UserGroup userGroup = userGroupService.findById(job.getIdUserGroupe());
                if (userGroup != null) {
                    if (StringUtils.isBlank(pays)) {
                        // si le pays est null, prendre le premier job similaire à son job
                        jobSort.add(job);
                    } else if (StringUtils.isNotBlank(pays) && StringUtils.equalsIgnoreCase(userGroup.getPays(), pays)) {
                        log.info("Job found #" + job.getJobName() + " for ldapId " + ldapId + " and country " + pays);
                        jobSort.add(job);
                    }

                }
            }
        }
        return jobSort;
    }

    public Job findByLdapIds(List<Jobs> jobs, String pays, Zone zone) {
        if (CollectionUtils.isNotEmpty(jobs)) {
            HashMap<Integer, Job> similarJobList = new HashMap<>();
            for (Jobs job : jobs) {
                List<Job> jobsUser = findByLdapId(job.getCn(), pays);
                if (CollectionUtils.isNotEmpty(jobsUser)) {
                    for (Job jobUser : jobsUser) {
                        if (jobUser != null) {
                            if (jobs.size() == 1 && StringUtils.isBlank(jobUser.getJobMemberLdap())) {
                                return jobUser;
                            }
                            try {
                                List<Jobs> jobsDuplicate = new ArrayList<>(jobs);
                                jobsDuplicate.remove(job);
                                String cnForSeveralJobs = Utils.getCnForSeveralJobs(jobsDuplicate);
                                Set<String> jobMemberLdap = new HashSet<>(Arrays.asList(cnForSeveralJobs.split(",")));
                                Set<String> jobMemberBdd = new HashSet<>();
                                if (StringUtils.isNotBlank(jobUser.getJobMemberLdap())) {
                                    jobMemberBdd.addAll(Arrays.asList(jobUser.getJobMemberLdap().split(",")));
                                }
                                if (zone != null && zone.getIdZone() != null) {
                                    LdapMembers ldapMembers = ldapMembersService.findByJobAndZone(jobUser.getIdJob(), zone.getIdZone());
                                    if (ldapMembers != null && StringUtils.isNotBlank(ldapMembers.getJobMemberLdap())) {
                                        jobMemberBdd.addAll(Arrays.asList(ldapMembers.getJobMemberLdap().split(",")));
                                    }
                                }
                                if (jobMemberLdap.equals(jobMemberBdd)) {
                                    return jobUser;
                                } else {
                                    ArrayList<String> allJob = new ArrayList<>();
                                    allJob.addAll(jobMemberLdap);
                                    allJob.addAll(jobMemberBdd);
                                    HashSet<String> allJobFilter = new HashSet<>();
                                    allJobFilter.addAll(allJob);
                                    int totalSimilar = allJob.size() - allJobFilter.size() + 1;
                                    similarJobList.put(totalSimilar, jobUser);
                                }
                            } catch (Exception ignored) {
                            }
                        }
                    }
                }
            }
            // Retourner le job le plus similaire du job LDAP
            if (MapUtils.isNotEmpty(similarJobList)) {
                int maxSimilarJobKey = Collections.max(similarJobList.keySet());
                return similarJobList.get(maxSimilarJobKey);
            }
        }
        return null;
    }

    public List<Job> findAllByLdapId(String ldapId) {
        return getSession().createCriteria(Job.class)
                .add(Restrictions.like("intituleJobLdap", ldapId))
                .list();
    }

    public Job findByRole(Integer role) {
        return (Job) getSession().createCriteria(Job.class)
                .add(Restrictions.eq("idRole", role))
                .setMaxResults(1).uniqueResult();
    }

    public Job getJobAbove(Job job) {
        Long idJobAbove = job.getAbove();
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
