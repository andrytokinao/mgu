package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * Created by tvillard on 11/09/2015.
 */
@Repository
public class LdapPeopleModification extends AbstractAction implements DepartUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private final int priority = 10;

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanDescription};

    @Autowired
    private PeopleDao peopleDao;

    @Inject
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
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            People userToUpdate = peopleDao.findByPrimaryKey(declaration.getUidUser());
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString()) &&
                    !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString(), "null")
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString())
                    && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString(), "null")) {

                userToUpdate.setLastName(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                userToUpdate.setFirstName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString());
                userToUpdate.setDisplayName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString() + " "
                        + jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {
                userToUpdate.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {
                userToUpdate.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString(), "null")) {
                userToUpdate.setTelephoneNumber(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString(), "null")) {
                userToUpdate.setDescription(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString());
            }

            if (StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString(), "null")) {
                userToUpdate.setUserpassword(null);
            }
            else {
                userToUpdate.setUserpassword(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
            }

            peopleDao.updateUser(userToUpdate);
            log.debug(message = "execute LdapPeopleModification : success");
            message = "Update user in ldap with uid=" + userToUpdate.getUid();
            result = true;
        }
        catch (Exception e) {
            log.error("Error when execute LdapPeopleModification ");
            message = "Error when execute LdapPeopleModification";
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public String[] getParams() {
        return params;
    }
}

