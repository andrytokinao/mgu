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
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class MailBoxModification extends AbstractAction implements UpdateUserAction, DepartUserAction {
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
            //Modification du compte mail uniquement en prod
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null && declaration.getUidUser() != null) {
                try {
                    People people = peopleDao.findByUid(declaration.getUidUser());
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String email = people.getEmail();

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn;
                    if(people.isActive()) {
                        //Modification de données
                         msgReturn = rpcOptimail.optimailUpdateUser(email, lastName, firstName);
                    }
                    else {
                        //Déclaration de départ
                         msgReturn = rpcOptimail.optimailUpdateUserForDepart(email);
                    }
                    if (msgReturn == null) {
                        result = true;
                    } else {
                        message = "Error while executing MailBox Modification: " + msgReturn;
                        log.error(message);
                        result = false;
                    }
                } catch (Exception e) {
                    message = "Error while executing MailBox Modification: exception when calling the webservice : " + e.getMessage();
                    log.error(message, e);
                    result = false;
                }

            } else {
                message = "Error while executing MailBox Modification:  declaration with id = " + declaration.getId() + "not found";
                log.error(message);
                result = false;
            }
        } else {
            result = true;
        }
    }

}

