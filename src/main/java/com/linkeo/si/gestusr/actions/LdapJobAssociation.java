package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.*;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.LdapMembersService;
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
import java.util.List;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanZone;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapJobAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final static int priority = 30;
    private String[] params = {GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanZone};

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private JobService jobService;

    @Autowired
    private LdapTemplate ldapTemplate;

    @Autowired
    LdapMembersService ldapMembersService;

    public String[] getParams() {
        return params;
    }

    @Override
    public void execute() {
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        boolean isFormer = false;
        List<Jobs> jobs;
        if (StringUtils.isNotBlank(jsonObject.optString(GestusrConstants.declarationDataBeanJob))) {
            try {

                Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                People p = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if( p == null){
                    p = Utils.ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());
                    isFormer = true;
                }
                if (p == null) {
                    message = "execute LdapJobAssociation : failure: uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                Name fullDn = isFormer ? formerPeopleDao.buildFullDn(p.getUid()) :  peopleDao.buildFullDn(p.getUid());
                if (fullDn == null) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " can't create fullDn";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                String jobName = getDataBeanJob(jsonObject);
                if (StringUtils.isEmpty(jobName)) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " unspecified jobName";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                log.debug("JobName: " + jobName);
                int idZone = getDataBeanZone(jsonObject);
                jobs = Utils.ldapFindJob(jobsDao, jobService, ldapMembersService, jobName, idZone);
                if (jobs == null && jobs.isEmpty()) {
                    message = "execute LdapJobAssociation : failure: uid" + declaration.getUidUser() + " unknown job in Ldap: " + jobName;
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                try {
                    message = "LdapJobAssociation : " + Utils.ldapAddMember(ldapTemplate, jobs, fullDn);
                    log.debug(getLogMessage());
                    result = true;
                } catch (Exception e) {
                    message = "Error when executing addMember " + fullDn + " into job " + jobName;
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
