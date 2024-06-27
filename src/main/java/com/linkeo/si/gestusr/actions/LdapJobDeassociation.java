package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.*;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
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

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanOldJob;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataFieldOrEmpty;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class LdapJobDeassociation extends AbstractAction implements DepartUserAction, UpdateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 25;
    private String[] params = {GestusrConstants.declarationDataBeanOldJob};

    @Autowired
    private LdapTemplate ldapTemplate;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    private JobService jobService;

    @Autowired
    private DeclarationService declarationService;

    public String[] getParams() {
        return params;
    }

    @Override
    public void execute() {
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        String jobName = getDataBeanOldJob(jsonObject);

        // deassociate from all actual jobs (in our known list)
        actuallyExecute(jobName);
    }

    private void actuallyExecute(String jobName) {
        People p = null;
        Name fullDn = null;
        List<Jobs> jobs;
        boolean isFormer = true;
        try {
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            p = Utils.ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());
            if (p == null ){
                p = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                isFormer = false;
            }
            if (p == null) {
                message = "execute LdapJobDeassociation : failure: uid " + declaration.getUidUser() + " does not exist in LDAP";
                log.error(getLogMessage());
                result = false;
                return;
            }
            fullDn = isFormer ? formerPeopleDao.buildFullDn(p.getUid()) : peopleDao.buildFullDn(p.getUid());

            if (fullDn == null) {
                message = "execute LdapJobDeassociation : failure: uid" + declaration.getUidUser() + " can't create fullDn";
                log.error(getLogMessage());
                result = false;
                return;
            }

            Job job = null;
            if (StringUtils.isNotBlank(jobName)) {
                job = jobService.findByName(jobName);
                if (job != null) {
                    jobs = Utils.getJobsForUser(ldapTemplate, fullDn.toString());
                    message = "LdapJobDeassociation : " + Utils.ldapRemoveMember(ldapTemplate, jobs, fullDn.toString());
                }
            }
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
