package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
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

    private String[] params = {};

    public String[] getParams() {
        return params;
    }

    private final int priority = 10;

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        if (declaration != null) {
            try {
                People people = peopleDao.findByUid(declaration.getUidUser());
                String firstName = people.getFirstName();
                String lastName = people.getLastName();
                String fullName = firstName + " " + lastName;
                JiraService jiraService = new JiraService();
                JSONObject resultExecuteService = jiraService.removeUserFromGroups(declaration.getUidUser(),
                        people.getEmail(), fullName, people.getUserpassword());
                String res = resultExecuteService.get("result").toString();
                if (StringUtils.equalsIgnoreCase(res, "true")) {
                    message = "update User in jira : success";
                    log.info(message);
                    result = true;
                } else {
                    message = "Error while executing JiraUtilisateur Update : result false of webservice";
                    log.error(message);
                    result = false;
                }
                log.info("le resultat d'execution de webservice est " + res);
            } catch (Exception e) {
                message = "Error while executing JiraUtilisateur Update: exception when calling the webservice : " + e.getMessage();
                log.error(message, e);
                result = false;
            }
        } else {
            message = "Error while executing JiraUtilisateur Update:  declaration with id = " + declaration.getId() + "not found";
            log.error(message);
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
