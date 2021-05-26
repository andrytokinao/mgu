package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.core.LdapTemplate;
import org.springframework.stereotype.Repository;

import javax.naming.Name;
import javax.naming.directory.BasicAttribute;
import javax.naming.directory.ModificationItem;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapJobAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final static int priority = 30;
    private String[] params = {GestusrConstants.declarationDataBeanJob};

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private LdapTemplate ldapTemplate;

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
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        Jobs jobs;
        if (StringUtils.isNotBlank(jsonObject.optString(GestusrConstants.declarationDataBeanJob))) {
            try {

                Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                People p = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (p == null) {
                    message = "execute LdapJobAssociation : failure: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                Name fullDn = peopleDao.buildFullDn(p.getUid());
                if (fullDn == null) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " can't create fullDn";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                String jobName = jsonObject.get(GestusrConstants.declarationDataBeanJob).toString();
                if (StringUtils.isEmpty(jobName)) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " unspecified jobName";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                log.debug("JobName: " + jobName);
                jobs = Utils.ldapFindJob(jobsDao, jobName);
                if (jobs == null) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " unknown job in Ldap: " + jobName;
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                try {
                    message = Utils.ldapAddMember(ldapTemplate, jobs, fullDn)
                            ? "execute LdapJobAssociation : success / add " + declaration.getUidUser() + " as member of job " + jobs.getCn()
                            : "execute LdapJobAssociation : " + declaration.getUidUser() + " already is member of job " + jobs.getCn();
                    log.debug(getLogMessage());
                    result = true;
                } catch (Exception e) {
                    message = "Error when executing addMember " + fullDn + " into Ldap job " + jobs.getCn();
                    log.error(message, e);
                    result = false;
                }
            } catch (Exception e) {
                message = "Error while executing LdapJobAssociation: " + e.getMessage();
                log.error(getLogMessage(), e);
                result = false;
            }
        } else {
            message = "Error while executing LdapJobAssociation: job should be mentioned";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
