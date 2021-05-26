package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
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

    private String[] params = {GestusrConstants.declarationUidResponsableOrRemplacant, GestusrConstants.declarationDataBeanLogin, GestusrConstants.declarationDataBeanLinkeoMail};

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

        //if (CoreUtils.isEnvProd()) {
            //Modification du compte mail uniquement en prod
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null && declaration.getUidUser() != null) {
                try {
                    People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                    if (people == null) {
                        message = "Error while executing MailBox Modification: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                        log.error(getLogMessage());
                        result = false;
                        return;
                    }
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String email = people.getEmail();
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn = "";
                    if (people.isActive()) {
                        //Modification de données
                        msgReturn = rpcOptimail.optimailUpdateUser(email, lastName, firstName);
                    } else {
                        // départ
                        People peopleResp = null;
                        String emailRedirect = null;
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString(), "null")) {
                            String uidResp = jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString();
                            if (uidResp != null) {
                                peopleResp = Utils.ldapGetPeopleByUid(peopleDao, uidResp);
                                if (peopleResp != null)
                                    emailRedirect = peopleResp.getEmail();
                            }
                        }
                        if (StringUtils.isEmpty(emailRedirect)) {
                            emailRedirect = "service@linkeo.com";
                        }
                        //Déclaration de départ
                        StringBuilder builder = new StringBuilder();
                        builder.append("Bonjour !\n\n");
                        builder.append(".. et merci pour votre email.\n");
                        builder.append("Nous vous informons que ");
                        builder.append(firstName);
                        builder.append(" ");
                        builder.append(lastName);
                        builder.append(" ne fait plus partie de la société Linkeo. ");
                        builder.append("Afin que votre requête soit traitée dans les meilleurs délais, ");
                        if (peopleResp != null && peopleResp.isActive()) {
                            builder.append("nous transférons votre email à son responsable, ");
                            builder.append(peopleResp.getFirstName());
                            builder.append(" ");
                            builder.append(peopleResp.getLastName());
                            builder.append(". ");
                            builder.append("Vous pouvez également le contacter quand vous le souhaitez au ");
                            builder.append(peopleResp.getTelephoneNumber());
                            builder.append(" ou ");
                            builder.append(peopleResp.getEmail());
                            builder.append("\n\n");
                        }
                        else {
                            builder.append("nous transférons votre email au Service Client Linkeo. ");
                            builder.append("Vous pouvez également les contacter quand vous le souhaitez au 09.72.67.01.67 ou service@linkeo.com\n\n");
                        }
                        builder.append("Très bonne journée à vous,\n");
                        builder.append("L'équipe Linkeo");
                        msgReturn = rpcOptimail.optimailUpdateUserForDepart(email, emailRedirect, builder.toString());
                    }
                    if (StringUtils.isNotEmpty(msgReturn)) {
                        message = "MailBoxModification : Skipping. Warning: " + msgReturn;
                        log.info("action : departure => Job: MailBoxModification declaration#" + declaration.getId() + " Success. Mail " + email + " not found => By passing");
                    }
                    result = true;
                } catch (Exception e) {
                    message = "Error while executing MailBox Modification: exception when calling the webservice : " + e.getMessage();
                    log.error(getLogMessage(), e);
                    result = false;
                }

            } else {
                message = "Error while executing MailBox Modification:  declaration#" + declaration.getId() + " not found";
                log.error(getLogMessage());
                result = false;
            }
        /*} else {
            result = true;
        }*/
    }

}

