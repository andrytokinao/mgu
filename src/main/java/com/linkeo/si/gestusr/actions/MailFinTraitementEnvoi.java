package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class MailFinTraitementEnvoi extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int priority = 90;
    private String[] params = {GestusrConstants.declarationDataBeanPassword};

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
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            try {
                People manager = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidCreateur());
                if (manager == null) {
                    message = "Send Mail fin Traitement: uid créateur " + declaration.getUidCreateur() + " n'existe pas dans LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                String emailManager = manager.getEmail();
                if (!CoreUtils.isEnvProd()) {
                    emailManager = GestusrConstants.EMAIL_DEV;
                }
                People user = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (user == null) {
                    message = "Send Mail fin Traitement: uid user " + declaration.getUidUser() + " n'existe pas dans LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String password = Utils.decrypt(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
                String msgBody = Utils.generateMessageArriveeBodyToManager(user.getFirstName(), user.getLastName(), user.getUid(), password);

                String env = (!CoreUtils.isEnvProd() ? "-" + CoreUtils.getExecEnv() : "");
                Utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, emailManager, String.format(GestusrConstants.MESSAGE_FIN_TRAITEMENT_SUBJECT_PATTERN, env), msgBody);

                message = "Send Mail fin Traitement : success";
                log.info(getLogMessage());
                result = true;
            } catch (NameNotFoundException e) {
                message = "Error while executing  MailFinTraitement :  People with uid " + declaration.getUidCreateur() + " not found";
                log.error(getLogMessage());
                result = false;
            }

        } else {
            message = "Error while executing  MailFinTraitement :  declaration#" + idDeclaration + " not found";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return this.priority;
    }


}
