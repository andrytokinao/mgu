package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JiraService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class JiraUtilisateurCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    @Inject
    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName, GestusrConstants.declarationDataBeanDateBeginLinkeo};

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
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        if (declaration != null) {
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString())
                    && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString())
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())) {
                try {
                    String firstName = jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString();
                    String lastName = jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString();
	                String fullName = firstName + " " + lastName;
	                String arrivalDate = jsonObject.get(GestusrConstants.declarationDataBeanDateBeginLinkeo).toString();
	                Date date = DateUtils.parseDate(arrivalDate, "yyyy-MM-dd'T'HH:mm:ssz");
	                if (date == null) {
		                // it seems that arrivalDate is not formatted properly. Let's try with predefined formats...
		                date = DateUtils.parseDate(arrivalDate);
		                if (date == null) {
			                date = declaration.getDateCreation();
		                }
	                }
                    People people = peopleDao.findByUid(declaration.getUidUser());
                    String password = people.getUserpassword();
                    JiraService jiraService = new JiraService();
                    JSONObject resultExecuteService = jiraService.createUser(declaration.getUidUser(),
                            jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), fullName, password);
                    String res = resultExecuteService.get("result").toString();
                    if (StringUtils.equalsIgnoreCase(res, "true")) {
	                    message = "add User to jira : success";
	                    log.info(message);
                        result = true;
                    } else {
                        message = "Error while executing  JiraUtilisateur Creation : result false of webservice";
                        log.error(message);
                        result = false;
                    }
                    log.info("le resultat d'execution de webservice est " + res);
                } catch (Exception e) {
                    message = "Error while executing  JiraUtilisateur Creation: exception when calling the webservice : " + e.getMessage();
                    log.error(message, e);
                    result = false;
                }

            } else {
                message = "Error while executing  JiraUtilisateur Creation:  declaration with id = " + declaration.getId() + "email, firstname or lastname should be mentioned";
                log.error(message);
                result = false;
            }
        } else {
            message = "Error while executing  JiraUtilisateur Creation:  declaration with id = " + declaration.getId() + "not found";
            log.error(message);
            result = false;
        }
    }
}
