package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

import javax.mail.Session;
import java.util.Properties;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class MailFinTraitementEnvoi extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int priority = 90;
    private String[] params = {};

    public String[] getParams() {
        return params;
    }

    @Inject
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
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            try {
                People manager = peopleDao.findByUid(declaration.getUidCreateur());
                String msgBody = GestusrConstants.MESSAGE_FIN_TRAITEMENT;
                Utils utils = new Utils();
                utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, manager.getEmail(), GestusrConstants.MESSAGE_FIN_TRAITEMENT_SUBJECT, msgBody);

                log.info("Send Mail fin Traitement : success");
                message = "Send Mail fin Traitement : success";
                result = true;
            } catch (NameNotFoundException e) {
                log.error("Errror while executing  MailFainTraitement :  Poeple with uid " + declaration.getUidCreateur() + " not found");
                message = "Errror while executing  MailFainTraitement :  Poeple with uid " + declaration.getUidCreateur() + " not found";
                result = false;
            }

        } else {
            log.error("Errror while executing  MailFainTraitement :  declaration with id = " + declaration.getId() + "not found");
            //log.error(e.getMessage());
            message = "Errror while executing  MailFainTraitement :  declaration with id = " + declaration.getId() + "not found";
            result = false;
        }


    }

    @Override
    public int getPriority() {
        return this.priority;
    }


}
