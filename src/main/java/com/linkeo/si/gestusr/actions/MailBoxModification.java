package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.optimail.dao.UserDao;
import com.linkeo.si.gestusr.hibernate.optimail.dao.VirtualAliasDao;
import com.linkeo.si.gestusr.services.ClientZimbraService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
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

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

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
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private PaysDao paysDao;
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
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                    Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                    DeclarationDataBean beanDeclaration = Utils.convertToDeclarationBean(jsonObject);

                    if (leavingDate == null) {
                        //Modification de données s'il y a un changement après enregistrement: email, lastName, firstName
                        ClassOfService newCos = clientZimbraService.cosUser(beanDeclaration.getJob());
                        boolean isDeclarationUpdated = clientZimbraService.updateAccountZimbra(newCos, beanDeclaration);
                        if(isDeclarationUpdated){
                            log.debug("Information user is updated: {}", beanDeclaration);
                        }
                    } else {
                        boolean isSendMessageVacation = false;
                        boolean isAccountUpdated = false;
                        ZimbraAccount accountDeparture = clientZimbraService.findAccountZimbraByUidUser(beanDeclaration.getUid());
                        if (accountDeparture != null) {
                            Hashtable<String, String> infoUser = new Hashtable<>();
                            infoUser.put("password_account", ClientZimbraService.generateRandomPassword(10));
                            infoUser.put("quota_bytes_storage_account", "0");

                            People peopleResp = null;
                            String uidResp = getDataBeanUidResponsableOrRemplacant(jsonObject);
                            if (StringUtils.isNotEmpty(uidResp)) {
                                peopleResp = Utils.ldapGetPeopleByUid(peopleDao, uidResp);
                                if (peopleResp != null) {
                                    String emailRedirect = peopleResp.getEmail();
                                    infoUser.put("mail_redirect_account", emailRedirect);
                                }
                            }

                            String pays = getDataBeanPays(jsonObject);
                            String langueCommunication = Utils.getLangueCommunicationPays(paysDao, pays);
                            // Paramètrage du message d'absence ou départ zimbra
                            String messageVacation = Utils.generateMessageVacationForUser(firstName, lastName, peopleResp, langueCommunication);
                            isSendMessageVacation = clientZimbraService.sendMailZimbra(people.getEmail(), people.getUserpassword(), peopleResp.getEmail(), messageVacation, ("FR".equalsIgnoreCase(langueCommunication)) ? "Départ" : "Departure");
                            isAccountUpdated = clientZimbraService.updateAccountZimbraOfDeparture(beanDeclaration.getUid(), infoUser);
                        }
                        if (isSendMessageVacation && isAccountUpdated) {
                            message = "Update account zimbra by #emailAccount: " + accountDeparture.getEmail();
                            log.info("action : departure => {}", message);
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

