package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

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

    private String[] params = {GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanLinkeoMail};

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
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            try {
                People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (people == null) {
                    message = "add User to jira : failure: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                String firstName = people.getFirstName();
                String lastName = people.getLastName();
                String fullName = firstName + " " + lastName;
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String password = Utils.decrypt(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
                JiraService jiraService = new JiraService();
                JSONObject resultExecuteService = jiraService.createUser(people.getUid(),
                        jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), fullName, password);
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
