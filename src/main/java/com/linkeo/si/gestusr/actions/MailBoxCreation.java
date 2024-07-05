package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.EmailUser;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.ClientZimbraService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.EmailUserService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.List;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class MailBoxCreation extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanLogin};

    public String[] getParams() {
        return params;
    }

    private final int priority = 30;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private CommercialDao commercialDao;

    @Autowired
    private ZoneDao zoneDao;

    @Autowired
    private EmailUserService emailUserService;
    @Autowired
    private ClientZimbraService clientZimbraService;

    public int getPriority() {
        return priority;
    }

    @Override
    public void execute() {

        //if (CoreUtils.isEnvProd()) {
        //Création du compte mail uniquement en prod
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        DeclarationDataBean declarationDataBean = new DeclarationDataBean();
        if (declaration != null && declaration.getUidUser() != null) {
            try {
                People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                if (people == null) {
                    message = "Error while executing MailBox Creation: uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                String firstName = people.getFirstName();
                String lastName = people.getLastName();
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String password = getDataBeanDecryptedPassword(jsonObject);
                String email = getDataBeanLinkeoEmail(jsonObject);
                String login = getDataBeanLogin(jsonObject);

                //mail de test
                if (email.contains("@linkeo.com")) {
                    email = email.replace("@linkeo.com", "@testlinkeo.com");
                }

                declarationDataBean.setFirstName(firstName);
                declarationDataBean.setLastName(lastName);
                declarationDataBean.setUid(people.getUid());
                declarationDataBean.setPassword(password);
                declarationDataBean.setLinkeoMail(email);


                HashMap zimbraInscription = clientZimbraService.zimbraInscription(declarationDataBean);
                if (zimbraInscription != null) {
                    String sender;
                    String receiver;
                    if (CoreUtils.isEnvProd()) {
                        sender = GestusrConstants.EMAIL_SUPPORT;
                        receiver = GestusrConstants.EMAIL_SUPPORT;
                    } else {
                        sender = GestusrConstants.EMAIL_DE_TEST;
                        receiver = GestusrConstants.EMAIL_DE_TEST;
                    }
                    HashMap<String, String> messageArriveeForGroups = Utils.generateMessageArriveeBodyToSupportForGroups(firstName, lastName, email);
                    Utils.sendEmail(sender, receiver, messageArriveeForGroups.get("subject"), messageArriveeForGroups.get("body"));

                    EmailUser emailUser = new EmailUser(email, login, 0);// On sauvegarde les données d'un compte e_mail d'un utilisatur dans la base de données MGU.
                    emailUserService.save(emailUser);
                    log.info("Mail : " + email + ", Login: " + login + " saved into database");
                    message = "Email creation successful: " + email;
                    log.info(getLogMessage());
                    result = true;
                } else {
                    message = "Error to call service zimbra: " + zimbraInscription.get("error").toString();
                    log.error(getLogMessage());
                    result = false;
                }
            } catch (Exception e) {
                message = "Process to create account zimbra is failed : " + e.getMessage();
                log.error(getLogMessage(), e);
                result = false;
            }
        } else {
            message = "Declaration by #idDeclaration" + declaration.getId() + " not found";
            log.error(getLogMessage());
            result = false;
        }
        /*} else {
            result = true;
        }*/
    }
}
