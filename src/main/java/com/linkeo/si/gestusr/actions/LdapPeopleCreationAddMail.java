package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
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
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapPeopleCreationAddMail extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    public int getPriority() {
        return 25;
    }

    private String[] params = { GestusrConstants.declarationDataBeanLinkeoMail};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Object emailObj = jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail);
            if (emailObj == null || !(emailObj instanceof String)) {
                message = "Error  when execute " + this.getClass().getSimpleName() + ": email vide or null";
                log.error(getLogMessage());
                result = false;
                return;
            }
            String email = (String) emailObj;
            if (StringUtils.equalsIgnoreCase(email, "null") || !StringUtils.endsWithIgnoreCase(email, "@linkeo.com")) {
                message = "Error  when execute " + this.getClass().getSimpleName() + ": email null ou ne finit pas par @linkeo.com";
                log.error(getLogMessage());
                result = false;
                return;
            }
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (StringUtils.isBlank(declaration.getUidUser())) {
                throw new IllegalArgumentException("Declaration#" + declaration.getId() + " cannot have empty uidUser value");
            }

            People p = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (p == null) {
                message = "Add email in ldap : failure: uid " + declaration.getUidUser() + " n'existe pas dans LDAP";
                log.error(getLogMessage());
                result = false;
                return;
            }

            //Ajout du mail apres creation car bug dans API LDAP, le mail n'est pas persisté en création
            p.setEmail(email);
            peopleDao.updateUser(p);

            message = "Add email " + email + " in ldap for uid=" + p.getUid();
            log.debug(getLogMessage());
            result = true;
        } catch (Exception e) {
            message = "Error  when execute " + this.getClass().getSimpleName() + ": " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        } finally {
            log.debug(getLogPrefix() + " Action " + this.getClass().getSimpleName() + ": " + (result ? "success" : "failure"));
        }
    }
}
