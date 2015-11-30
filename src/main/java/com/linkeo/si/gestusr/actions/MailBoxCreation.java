package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class MailBoxCreation extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {

        if (CoreUtils.isEnvProd()) {
            //Création du compte mail uniquement en prod
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null && declaration.getUidUser() != null) {
                try {
                    People people = peopleDao.findByUid(declaration.getUidUser());
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String password = people.getUserpassword();
                    String email = people.getEmail();

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn = rpcOptimail.optimailInscription(email, lastName, firstName, password);
                    if (msgReturn == null) {
                        result = true;
                    } else {
                        message = "Error while executing MailBox Creation: " + msgReturn;
                        log.error(message);
                        result = false;
                    }
                } catch (Exception e) {
                    message = "Error while executing MailBox Creation: exception when calling the webservice : " + e.getMessage();
                    log.error(message, e);
                    result = false;
                }

            } else {
                message = "Error while executing MailBox Creation: declaration with id = " + declaration.getId() + "not found";
                log.error(message);
                result = false;
            }
        } else {
            result = true;
        }
    }
}
