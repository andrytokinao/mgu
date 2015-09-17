package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class JiraUtilisateurModification extends AbstractAction { //implements UpdateUserAction, DepartUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Inject
    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    private String[] params = {GestusrConstants.declarationDataBeanPersonalMail, GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName};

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
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString())
                    && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString(), "null")
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString())
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())) {
                try {
                    String firstName = jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString();
                    String lastName = jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString();
                    String fullName = firstName + " " + lastName;
                    JiraService jiraService = new JiraService();
                    People people = peopleDao.findByUid(declaration.getUidUser());
                    JSONObject resultExecuteService = jiraService.updateUser(declaration.getUidUser(),
                            jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString(), fullName, people.getUserpassword());
                    String res = resultExecuteService.get("result").toString();
                    if (StringUtils.equalsIgnoreCase(res, "true")) {
                        log.info("update User in jira : success");
                        message = "update User in jira : success";
                        result = true;
                    } else {
                        message = "Errror while executing  JiraUtilisateur Update : result false of webservice";
                        log.error(message);
                        result = false;
                    }
                    log.info("le resultat d'execution de webservice est " + res);
                } catch (Exception e) {
                    message = "Errror while executing  JiraUtilisateur Update: exception when calling the webservice : " + e.getMessage();
                    log.error(message, e);
                    result = false;
                }

            } else {
                message = "Errror while executing  JiraUtilisateur Update:  declaration with id = " + declaration.getId() + "email, firstname or lastname should be mentioned";
                log.error(message);
                result = false;
            }
        } else {
            message = "Errror while executing  JiraUtilisateur Update:  declaration with id = " + declaration.getId() + "not found";
            log.error(message);
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }

}
