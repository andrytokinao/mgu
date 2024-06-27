package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class JiraUtilisateurModification extends AbstractAction implements DepartUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    private String[] params = {};

    public String[] getParams() {
        return params;
    }

    private final int priority = 10;

    @Override
    public void execute() {
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            try {
//                People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                People people = Utils.ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());

                if (people == null) {
                    message = "update User in jira : failure: uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                String firstName = people.getFirstName();
                String lastName = people.getLastName();
                String fullName = firstName + " " + lastName;
                JiraService jiraService = new JiraService();
                JSONObject resultExecuteService = jiraService.removeUserFromGroups(people.getUid(),
                        people.getEmail(), fullName.trim(), "");
                String res = resultExecuteService.get("result").toString();
                if (StringUtils.equalsIgnoreCase(res, "true")) {
                    message = "update User in jira : success";
                    log.info(getLogMessage());
                    result = true;
                } else {
                    message = "Skipping : uid#" + declaration.getUidUser() + " non-jira user";
                    log.info(getLogMessage());
                    result = true;
                }
                log.info("le resultat d'execution de webservice est " + res);
            } catch (Exception e) {
                message = "update User in jira : failure: exception when calling the webservice : " + e.getMessage();
                log.error(getLogMessage(), e);
                result = false;
            }
        } else {
            message = "update User in jira : failure: declaration#" + declaration.getId() + "not found";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
