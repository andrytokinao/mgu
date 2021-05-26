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
            GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanDescription,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanDateLeavingLinkeo};

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private ZoneDao zoneDao;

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
            if (declaration == null) {
                message = "Error when execute LdapPeopleModification: declaration#" + idDeclaration + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            if (StringUtils.isEmpty(declaration.getUidUser())) {
                message = "Error when execute LdapPeopleModification: declaration#" + idDeclaration + " without uid";
                log.error(getLogMessage());
                result = false;
                return;
            }
            People userToUpdate = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (userToUpdate == null) {
                message = "Error when execute LdapPeopleModification: user " + declaration.getUidUser() + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString().trim()) &&
                    !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString(), "null")
                    && StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString().trim())
                    && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString(), "null")) {

                userToUpdate.setLastName(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString().trim());
                userToUpdate.setFirstName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString().trim());
                userToUpdate.setDisplayName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString().trim() + " "
                        + jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString().trim());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {
                userToUpdate.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {
                userToUpdate.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString().trim());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString(), "null")) {
                userToUpdate.setTelephoneNumber(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString().trim());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString(), "null")) {
                userToUpdate.setDescription(jsonObject.get(GestusrConstants.declarationDataBeanDescription).toString().trim());
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString(), "null")) {
                userToUpdate.setPostalCode(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString().trim());
            }
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString(), "null")) {
                userToUpdate.setStreet(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString().trim());
            }
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString(), "null")) {
                userToUpdate.setCity(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString().trim());
            }
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString(), "null")) {
                userToUpdate.setIsInactive(true);
            }

            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString().trim()) && StringUtils.isNumeric(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString())) {
                Zone zone = zoneDao.findById(Integer.parseInt(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString().trim()));
                if (zone != null) {
                    userToUpdate.setEmployeetype(zone.getIntituleZoneCommercial());
                }
            }

            peopleDao.updateUser(userToUpdate);
            message = "Update user in ldap with uid=" + userToUpdate.getUid();
            log.debug(getLogMessage());
            result = true;
        } catch (Exception e) {
            message = "Error when execute LdapPeopleModification: " + e.getMessage();
            log.error(getLogMessage(), e);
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

