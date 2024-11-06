package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.optimail.dao.UserDao;
import com.linkeo.si.gestusr.hibernate.optimail.entities.User;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.ClientZimbraService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.zimbra.entity.ClassOfService;
import com.linkeo.zimbra.entity.ZimbraAccount;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.Hashtable;

import static com.linkeo.si.gestusr.utils.GestusrConstants.EMAIL_SUPPORT;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;
import static com.linkeo.si.gestusr.utils.Utils.*;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class MailBoxModification extends AbstractAction implements UpdateUserAction, DepartUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());


    private String[] params = {GestusrConstants.declarationUidResponsableOrRemplacant, GestusrConstants.declarationDataBeanLogin, GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanMailRedirection, GestusrConstants.declarationDataBeanJob};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private PaysDao paysDao;

    @Autowired
    private UserDao userDao;

    @Autowired
    private ClientZimbraService clientZimbraService;

    @Override
    public void execute() {

        //if (CoreUtils.isEnvProd()) {
        //Modification du compte mail uniquement en prod

        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            try {
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                //Pour changer le format des dates car getDataBeanDate ne peut accepter EAT(par exemple)
                jsonObject = changeDateFormat(jsonObject);
                Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());

                if (people == null) {
                    message = "Error while executing MailBox Modification: uid " + declaration.getUidUser() + " does not exist in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                String firstName = people.getFirstName();
                String lastName = people.getLastName();

                DeclarationDataBean beanDeclaration = Utils.convertToDeclarationBean(jsonObject);
                beanDeclaration.setFirstName(firstName);
                beanDeclaration.setLastName(lastName);

                if (leavingDate == null) {
                    ClassOfService newCos = clientZimbraService.cosUser(beanDeclaration.getJob());
                    boolean isDeclarationUpdated = clientZimbraService.updateAccountZimbra(peopleDao, newCos, beanDeclaration, beanDeclaration.getLinkeoMail());
                    if (isDeclarationUpdated) {
                        log.debug("Information user is updated: {}", beanDeclaration);
                    }
                } else {
                    // la personne va nous quitter. faisons en sorte qu'elle n'accede plus a ses mails
                    //Vérifions si elle est dans optimail
                    ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
                    String strIdUser = rpcOptimail.getIdUserByEmail(beanDeclaration.getLinkeoMail());
                    long idUser = 0;
                    try {
                        idUser = Long.parseLong(strIdUser);
                    } catch (Exception ignored) {
                    }
                    if (idUser > 0) {
                        User optimailuser = userDao.findById(idUser);
                        if (optimailuser != null) {
                            optimailuser.setPassword(Utils.generatePasswordFromDeparture());
                            optimailuser.setOnvacation(1);
                            userDao.update(optimailuser);
                        }
                    }
                    boolean isSendMessageVacation = false;
                    boolean isAccountUpdated = false;
                    String uidZimbraUser = getNameFromMail(beanDeclaration.getLinkeoMail());
                    ZimbraAccount accountDeparture = ClientZimbraService.findAccountZimbraByUidUser(uidZimbraUser);
                    if (accountDeparture != null) {
                        Hashtable<String, String> infoUser = new Hashtable<>();
                        infoUser.put("password_account", ClientZimbraService.generateRandomPassword(10));
                        infoUser.put("quota_bytes_storage_account", "0");

                        People peopleResp = null;

                        // définir une redirection de ses emails vers son responsable
                        String uidResp = getDataBeanUidResponsableOrRemplacant(jsonObject);
                        String emailRedirect = "";
                        if (StringUtils.isNotEmpty(uidResp)) {
                            peopleResp = Utils.ldapGetPeopleByUid(peopleDao, uidResp);
                            if (peopleResp != null) {
                                emailRedirect = peopleResp.getEmail();
                                infoUser.put("mail_redirect_account", emailRedirect);
                            }
                        } else
                            emailRedirect = DEFAULT_EMAIL_REDIRECT;
                        String pays = getDataBeanPays(jsonObject);
                        String langueCommunication = Utils.getLangueCommunicationPays(paysDao, pays);
                        String messageVacation = Utils.generateMessageVacationForUser(firstName, lastName, peopleResp, langueCommunication);
                        isSendMessageVacation = Utils.sendEmail(EMAIL_SUPPORT, emailRedirect, "Déclaration de départ", messageVacation);
                        isAccountUpdated = clientZimbraService.updateAccountZimbraOfDeparture(uidZimbraUser, infoUser);
                    }
                    if (isSendMessageVacation && isAccountUpdated) {
                        message = "Update account zimbra by #emailAccount: " + accountDeparture.getEmail();
                        log.warn("action : departure => {}", message);
                        result = true;
                    } else {
                        message = "Process to updated account to account by #id is failed: " + accountDeparture.getId();
                        log.info("action : departure => {}", message);
                    }
                }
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
    }
}

