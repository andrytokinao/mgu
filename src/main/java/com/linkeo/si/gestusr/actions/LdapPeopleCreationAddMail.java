package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ldap.NameNotFoundException;
import org.springframework.stereotype.Repository;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapPeopleCreationAddMail extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    public int getPriority() {
        return 15;
    }

    private String[] params = { GestusrConstants.declarationDataBeanLinkeoMail };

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
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {

                Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                if (StringUtils.isBlank(declaration.getUidUser())) {
                    throw new IllegalArgumentException("Declaration#" + declaration.getId() + " cannot have empty uidUser value");
                }

                People p = peopleDao.findByUid(declaration.getUidUser().toLowerCase());

                //Ajout du mail apres creation car bug dans API LDAP, le mail n'est pas persisté en création
                p.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim());
                peopleDao.updateUser(p);

                message = "Add email in ldap for uid=" + p.getUid();
                log.debug(message);
            }

            result = true;
        } catch (Exception e) {
            message = "Error  when execute " + this.getClass().getSimpleName() + ": " + e.getMessage();
            log.error(message, e);
            result = false;
        } finally {
            log.debug("Action " + this.getClass().getSimpleName() + ": " + (result ? "success" : "failure"));
        }
    }
}
