package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.optimail.dao.UserDao;
import com.linkeo.si.gestusr.hibernate.optimail.dao.VirtualAliasDao;
import com.linkeo.si.gestusr.hibernate.optimail.entities.User;
import com.linkeo.si.gestusr.hibernate.optimail.entities.VirtualAlias;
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

import java.util.Date;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class MailBoxModification extends AbstractAction implements UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationUidResponsableOrRemplacant, GestusrConstants.declarationDataBeanLogin, GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanMailRedirection};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private PaysDao paysDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private VirtualAliasDao virtualAliasDao;

    @Override
    public void execute() {

        //if (CoreUtils.isEnvProd()) {
            //Modification du compte mail uniquement en prod

            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null && declaration.getUidUser() != null) {
                try {
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);

                    Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                    People people = leavingDate == null ? Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser()) :  Utils.ldapGetPeopleByUid(formerPeopleDao, declaration.getUidUser());

                    if (people == null) {
                        message = "Error while executing MailBox Modification: uid " + declaration.getUidUser() + " does not exist in LDAP";
                        log.error(getLogMessage());
                        result = false;
                        return;
                    }
                    String firstName = people.getFirstName();
                    String lastName = people.getLastName();
                    String email = people.getEmail();

                    boolean mailRedirection = getDataMailRedirection(jsonObject);

                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String msgReturn = "";
                    String msgRedirect = "";
                    if (leavingDate == null) {
                        //Modification de données
                        msgReturn = rpcOptimail.optimailUpdateUser(email, lastName, firstName);
                    } else {
                        // départ
                        People peopleResp = null;
                        String emailRedirect = null;
                        String uidResp = getDataBeanUidResponsableOrRemplacant(jsonObject);
                        if (StringUtils.isNotEmpty(uidResp)) {
                            peopleResp = Utils.ldapGetPeopleByUid(peopleDao, uidResp);
                            if (peopleResp != null) {
                                emailRedirect = peopleResp.getEmail();
                            }
                        }

                        //Déclaration de départ
                        String pays = getDataBeanPays(jsonObject);
                        String langueCommunication = Utils.getLangueCommunicationPays(paysDao, pays);
                        String messageVacation = Utils.generateMessageVacationForUser(firstName, lastName, peopleResp, langueCommunication);
                        String strIdUser = rpcOptimail.getIdUserByEmail(email);
                        long idUser = 0;

                        try {
                            idUser = Long.parseLong(strIdUser);
                        } catch (Exception ignored) {
                        }

                        if (idUser > 0) {
                            User optimailuser = userDao.findById(idUser);
                            if (optimailuser != null) {
                                optimailuser.setVacationText(messageVacation);
                                optimailuser.setPassword(Utils.generatePasswordFromDeparture());
                                optimailuser.setOnvacation(1);
                                userDao.update(optimailuser);

                                // en cas de redirection du mail de l'utilisateur
                                if (mailRedirection) {
                                    if (StringUtils.isNotBlank(emailRedirect)) {
                                        String strIdUserRedirect = rpcOptimail.getIdUserByEmail(emailRedirect);
                                        try {
                                            long idUserRedirect = Long.parseLong(strIdUserRedirect);
                                            VirtualAlias virtualAlias = new VirtualAlias(email, emailRedirect, idUserRedirect);
                                            virtualAliasDao.save(virtualAlias);
                                            msgRedirect = "\\ Mail redirected to his manager " + emailRedirect;
                                        } catch (Exception ignored) {
                                            log.error("MailBoxModification: Error when redirecting the user's mails #" + idUser + " => " + strIdUserRedirect);
                                        }
                                    }
                                }
                            } else {
                                message = "MailBoxModification: Skipping. Warning: User #" + idUser + " does not exist in optimail";
                            }
                        } else {
                            message = "MailBoxModification: Skipping. Warning: The Optimail account does not exist for the email address " + email;
                        }
                    }
                    if (StringUtils.isNotEmpty(msgReturn)) {
                        message = "MailBoxModification : Skipping. Warning: " + msgReturn;
                        log.info("action : departure => Job: MailBoxModification declaration#" + declaration.getId() + " Success. Mail " + email + " not found => By passing");
                    } else {
                        message = "Execute MailBoxModification : success " + msgRedirect;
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

