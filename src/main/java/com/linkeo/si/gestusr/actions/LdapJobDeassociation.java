package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Repository;

import javax.naming.Name;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class LdapJobDeassociation extends AbstractAction implements DepartUserAction, UpdateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 30;
    private String[] params = {GestusrConstants.declarationDataBeanOldJob};

    @Autowired
    private LdapTemplate ldapTemplate;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    private DeclarationService declarationService;

    public String[] getParams() {
        return params;
    }

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        /*JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        String jobName = jsonObject.get(GestusrConstants.declarationDataBeanOldJob).toString();*/

        // deassociate from all actual jobs (in our known list)
        actuallyExecute(null);
    }

    private void actuallyExecute(String jobName) {
        People p = null;
        Name fullDn = null;
        Jobs jobs;

        try {
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            p = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (p == null) {
                message = "execute LdapJobDeassociation : failure: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                log.error(getLogMessage());
                result = false;
                return;
            }
            fullDn = peopleDao.buildFullDn(p.getUid());
            if (fullDn == null) {
                message = "execute LdapJobDeassociation : failure: uid" + declaration.getUidUser() + " can't create fullDn";
                log.error(getLogMessage());
                result = false;
                return;
            }

            boolean userRemoved = false;
            JobsList enumJob = null;
            if (StringUtils.isNotBlank(jobName)) {
                enumJob = JobsList.getJobByName(jobName);
                if (enumJob != null) {
                    jobs = Utils.ldapFindJob(jobsDao, enumJob);
                    if (jobs != null) {
                        userRemoved = Utils.ldapRemoveMember(ldapTemplate, jobs, fullDn.toString());
                        if (userRemoved) {
                            log.debug(getLogPrefix() + " Remove " + declaration.getUidUser() + " from job " + jobName);
                        } else {
                            log.warn(getLogPrefix() + " User " + declaration.getUidUser() + " not found in job " + jobName);
                        }
                    }
                }
            }
            if (!userRemoved) {
                for (JobsList jb : JobsList.values()) {
                    // skip the one already checked
                    if (enumJob != null && StringUtils.equals(enumJob.getLdapId(), jb.getLdapId())) {
                        continue;
                    }
                    jobs = Utils.ldapFindJob(jobsDao, jb);
                    if (jobs != null) {
                        userRemoved = Utils.ldapRemoveMember(ldapTemplate, jobs, fullDn.toString());
                        if (userRemoved) {
                            log.debug(getLogPrefix() + " Remove " + declaration.getUidUser() + " from job " + jb.getLabel());
                        }
                    }
                }
            }
            if (!userRemoved) {
                log.warn(getLogPrefix() + " User " + declaration.getUidUser() + " was associated with no known job in our list");
            }

            message = "LdapJobDeassociation : sucess";
            log.debug(getLogMessage());
            result = true;
        } catch (Exception e) {
            message = "Error while executing  LdapJobDeassociation: " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
