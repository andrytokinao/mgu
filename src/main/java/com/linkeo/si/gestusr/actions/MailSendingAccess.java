package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.optimail.dao.UserDao;
import com.linkeo.si.gestusr.hibernate.optimail.entities.User;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.HashMap;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

@Repository
public class MailSendingAccess extends AbstractAction implements CreateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private final int priority = Utils.MAIL_SENDING_ACCESS_PRIORITY;

    private String[] params = {GestusrConstants.declarationDataBeanUid, GestusrConstants.declarationDataBeanPays,
            GestusrConstants.declarationDataBeanDateBeginLinkeo, GestusrConstants.declarationDataBeanPersonalMail,
            GestusrConstants.declarationDataBeanLinkeoMail};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PaysDao paysDao;

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private UserDao userDao;

    @Override
    public void execute() {
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);
        String personalMail = getDataBeanPersonnalEmail(jsonObject);
        Date dateBeginLinkeo = getDataBeanDateBeginLinkeo(jsonObject);
        String linkeoMail = getDataBeanLinkeoEmail(jsonObject);
        String uidUser = getDataBeanUidUser(jsonObject);
        String pays = getDataBeanPays(jsonObject);

        if (StringUtils.isBlank(personalMail)) {
            log.info("MailSendingAccess: Skipping. Info: No personal email");
            result = true;
            return;
        }

        if (StringUtils.isBlank(linkeoMail) || dateBeginLinkeo == null) {
            log.error("Error when executing " + this.getClass().getSimpleName() + ": email or dateBeginLinkeo null");
            result = false;
            return;
        }
        try {
            People ldapUser = Utils.ldapGetPeopleByUid(peopleDao, uidUser);
            if (ldapUser == null) {
                log.error("Error when executing: uid " + uidUser + " does not exist in LDAP");
                result = false;
                return;
            }
            ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
            String strIdUser = rpcOptimail.getIdUserByEmail(linkeoMail);
            long idUser = 0;
            try {
                idUser = Long.parseLong(strIdUser);
            } catch (Exception ignored) {
            }
            User optimailuser = userDao.findById(idUser);
            if (optimailuser == null) {
                log.error("Error when executing: user with mail " + linkeoMail + " does not exist in OPTIMAIL");
                result = false;
                return;
            }
            HashMap<String, String> mailSendingAccess = Utils.generateMessageAccessListForUser(ldapUser, optimailuser, paysDao, pays);
            if (mailSendingAccess != null && !mailSendingAccess.isEmpty()) {
                Utils.sendEmail(GestusrConstants.EMAIL_SUPPORT, personalMail, mailSendingAccess.get("subject"), mailSendingAccess.get("body"));
                message = "Send Mail access : success";
                result = true;
                log.info("Send Mail access : success to " + personalMail);
            }
        } catch (Exception exception) {
            message = "Send Mail access : failed";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return this.priority;
    }
}
