package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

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

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public void execute() {

        //if (CoreUtils.isEnvProd()) {
            //Création du compte mail uniquement en prod
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null && declaration.getUidUser() != null) {
                try {
                    People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                    if (people == null) {
                        message = "Error while executing MailBox Creation: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                        log.error(getLogMessage());
                        result = false;
                        return;
                    }
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                    String password = Utils.decrypt(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
                    String email = jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString();
                    String login = jsonObject.get(GestusrConstants.declarationDataBeanLogin).toString();

                    //TODO Code Specifique Commercial : il faudra pouvoir trouver les groupes optimail en fonction du job
                    List<Commercial> commercials = commercialDao.findByProperty("uidCommercial", people.getUid());
                    Zone zone = null;
                    String organisation = null;
                    if (commercials.size() == 1) {
                        Commercial commercial = commercials.get(0);
                        zone = zoneDao.findById(commercial.getZone());
                        organisation = zone.getOrganisation();
                        //TODO
                        // pour le groupe a ajouter dans optimail
                    }

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn = rpcOptimail.optimailInscription(email, lastName, firstName, password, login);
                    if (msgReturn == null) {
                        //TODO supprimer l'envoi du mail quand le service d'ajout aux groupes sera en place dans Optimail
                        String sender;
                        String receiver;
                        if (CoreUtils.isEnvProd()) {
                            sender = GestusrConstants.EMAIL_SUPPORT;
                            receiver = GestusrConstants.EMAIL_SUPPORT;
                        } else {
                            sender = GestusrConstants.EMAIL_DEV;
                            receiver = GestusrConstants.EMAIL_DEV;
                        }
                        String subject = "[MGU] Associer un compte mail aux groupes Optimail";
                        String message = Utils.generateMessageArriveeBodyToSupportForGroups(firstName, lastName, email);
                        Utils.sendEmail(sender, receiver, subject, message);
                        message = "Email creation successful: " + email;
                        log.info(getLogMessage());
                        result = true;
                    } else {
                        message = "Error while executing MailBox Creation: " + msgReturn;
                        log.error(getLogMessage());
                        result = false;
                    }
                } catch (Exception e) {
                    message = "Error while executing MailBox Creation: exception when calling the webservice : " + e.getMessage();
                    log.error(getLogMessage(), e);
                    result = false;
                }

            } else {
                message = "Error while executing MailBox Creation: declaration#" + declaration.getId() + " not found";
                log.error(getLogMessage());
                result = false;
            }
        /*} else {
            result = true;
        }*/
    }
}
