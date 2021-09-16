package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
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

import java.util.HashMap;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanDecryptedPassword;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanPays;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
public class MailFinTraitementEnvoi extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int priority = 90;
    private String[] params = {GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanPays};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PaysDao paysDao;

    @Autowired
    private PeopleDao peopleDao;

    @Override
    public void execute() {
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            try {
                People manager = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidCreateur());
                if (manager == null) {
                    message = "Send Mail end Processing: creator uid " + declaration.getUidCreateur() + " does not exist in LDAP";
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
                    message = "Send Mail end Processing: creator uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String password = getDataBeanDecryptedPassword(jsonObject);
                String pays = getDataBeanPays(jsonObject);
                String langueCommunication = Utils.getLangueCommunicationPays(paysDao, pays);
                HashMap<String, String> mailArrive = Utils.generateMessageArriveeToManager(langueCommunication, user.getFirstName(), user.getLastName(), user.getUid(), password);
                String env = (!CoreUtils.isEnvProd() ? "-" + CoreUtils.getExecEnv() : "");
                Utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, emailManager, String.format(mailArrive.get("subject"), env), mailArrive.get("body"));

                message = "Send Mail end Processing : success";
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
