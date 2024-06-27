package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

import java.util.HashMap;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class MailFinTraitementUpdateEnvoi extends AbstractAction implements UpdateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int priority = 90;
    private String[] params = {};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Override
    public void execute() {
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            try {

                String emailSupport = GestusrConstants.EMAIL_SUPPORT;
                if (!CoreUtils.isEnvProd()) {
                    emailSupport = GestusrConstants.EMAIL_DEV;
                }
                People user = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (user == null) {
                    user = Utils.ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());
                }
                if (user == null) {
                    message = "Send Mail end Processing : creator uid" + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                HashMap<String, String> messageModificationEffective = Utils.generateMessageUpdateUserBodyToSupport(user.getFirstName(), user.getLastName());
                String env = (!CoreUtils.isEnvProd() ? "-" + CoreUtils.getExecEnv() : "");
                Utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, emailSupport, String.format(messageModificationEffective.get("subject"), env), messageModificationEffective.get("body"));

                message = "Send Mail end Processing : success";
                log.info(getLogMessage());
                result = true;
            } catch (NameNotFoundException e) {
                message = "Error while executing  MailFinTraitementUpdate :  People with uid " + declaration.getUidCreateur() + " not found";
                log.error(getLogMessage());
                result = false;
            }

        } else {
            message = "Error while executing  MailFinTraitementUpdate :  declaration#" + idDeclaration + " not found";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return this.priority;
    }


}
