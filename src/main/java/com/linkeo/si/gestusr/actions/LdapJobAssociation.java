package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

import javax.naming.Name;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapJobAssociation extends AbstractAction implements CreateUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 30;
    private String[] params = {GestusrConstants.declarationDataBeanJob};

    @Autowired
    private JobsDao jobsDao;

    @Autowired
    private PeopleDao peopleDao;

    @Inject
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
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        People p;
        Jobs jobs;
        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanJob).toString())) {
            try {

                Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                p = peopleDao.findByUid(declaration.getUidUser());
                Name fullDn = peopleDao.buildFullDn(p.getUid());

                try {
                    String jobName = jsonObject.get(GestusrConstants.declarationDataBeanJob).toString();
                    jobs = jobsDao.findByPrimaryKey(JobsList.getJobByName(jobName).getLdapId());
                    jobsDao.addMember(jobs, fullDn);

                    log.debug(message = "execute LdapJobAssociation : success");
                    message = "LdapJobAssociation : sucess";
                    result = true;

                } catch (NameNotFoundException e) {
                    message = "Errror while executing  LdapJobAssociation uid " + declaration.getUidUser() + " not found in Ldap";
                    log.error(message);
                    result = false;
                }

            } catch (Exception e) {
                message = "Errror while executing  LdapJobAssociation: job with Id " + jsonObject.get(GestusrConstants.declarationDataBeanJob).toString() + " not found \"";
                log.error(message);
                log.error(e.getMessage());
                result = false;
            }


        } else {
            message = "Errror while executing  LdapJobAssociation job should be mentioned";
            log.error(message);
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
