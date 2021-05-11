package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.CoreUtils;
import com.linkeo.si.gestusr.utils.GestusrConstants;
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

    private String[] params = {GestusrConstants.declarationUidResponsableOrRemplacant, GestusrConstants.declarationDataBeanLoginLinkeo, GestusrConstants.declarationDataBeanLinkeoMail};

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
                    People people = peopleDao.findByUid(declaration.getUidUser());
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String email = people.getEmail();
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn;
                    if (people.isActive()) {
                        //Modification de données
                        String loginLinkeo = jsonObject.get(GestusrConstants.declarationDataBeanLoginLinkeo).toString();
                        msgReturn = rpcOptimail.optimailUpdateUser(email, lastName, firstName, loginLinkeo);
                    } else {
                        People peopleResp = null;
                        String emailRedirect = null;
                        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString(), "null")) {
                            String uidResp = jsonObject.get(GestusrConstants.declarationUidResponsableOrRemplacant).toString();
                            try {
                                peopleResp = peopleDao.findByUid(uidResp);
                                emailRedirect = peopleResp.getEmail();
                            } catch (Exception e) {
                                //pas de correspondance
                            }
                        }
                        else {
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
                message = "Error while executing MailBox Modification:  declaration with id = " + declaration.getId() + " not found";
                log.error(message);
                result = false;
            }
        /*} else {
            result = true;
        }*/
    }

}

