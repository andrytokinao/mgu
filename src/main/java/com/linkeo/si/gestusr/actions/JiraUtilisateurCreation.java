package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class JiraUtilisateurCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private JobService jobService;

    private String[] params = {GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanJob};

    public String[] getParams() {
        return params;
    }

    @Override
    public void execute() {
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            try {
                People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (people == null) {
                    message = "add User to jira : failure: uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
                if (jobByName.isJiraUser()) {
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String fullName = firstName + " " + lastName;
                    String password = getDataBeanDecryptedPassword(jsonObject);
                    JiraService jiraService = new JiraService();
                    JSONObject resultExecuteService = jiraService.createUser(people.getUid(),
                            getDataBeanLinkeoEmail(jsonObject), fullName, password);
                    String res = resultExecuteService.get("result").toString();
                    if (StringUtils.equalsIgnoreCase(res, "true")) {
                        message = "add User to jira : success";
                        log.info(getLogMessage());
                        result = true;
                    } else {
                        message = "add User to jira : failure: webservice response was 'false'";
                        log.error(getLogMessage());
                        result = false;
                    }
                    log.info("le resultat d'execution de webservice est " + res);
                } else {
                    message = "JiraUtilisateurCreation : Skipping : uid#" + declaration.getUidUser() + " non-jira user";
                    result = true;
                }
            } catch (Exception e) {
                message = "add User to jira : failure: exception when calling the webservice : " + e.getMessage();
                log.error(getLogMessage(), e);
                result = false;
            }

        } else {
            message = "add User to jira : failure: declaration#" + declaration.getId() + "not found";
            log.error(getLogMessage());
            result = false;
        }
    }
}
