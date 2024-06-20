package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.FormerPeopleDao;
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

import java.util.Date;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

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
    private FormerPeopleDao formerPeopleDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private ZoneDao zoneDao;

    @Override
    public void execute() {
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                message = "Error when executing LdapPeopleModification: declaration#" + idDeclaration + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            if (StringUtils.isEmpty(declaration.getUidUser())) {
                message = "Error when executing LdapPeopleModification: declaration#" + idDeclaration + " without uid";
                log.error(getLogMessage());
                result = false;
                return;
            }
            People userToUpdate = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (userToUpdate == null) {
                message = "Error when executing LdapPeopleModification: user " + declaration.getUidUser() + " not found";
                log.error(getLogMessage());
                result = false;
                return;
            }
            Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
            if (leavingDate != null)
                peopleDao.removeUser(userToUpdate);

            String lastName = getDataBeanLastName(jsonObject);
            String firstName = getDataBeanFirstName(jsonObject);
            userToUpdate.setLastName(lastName);
            userToUpdate.setFirstName(firstName);
            userToUpdate.setDisplayName(firstName + " " + lastName);

            String email = getDataBeanLinkeoEmail(jsonObject);
            if (StringUtils.isNotBlank(email)) {
                userToUpdate.setEmail(email);
            }

            String telNumber = getDataBeanTelLinkeo(jsonObject);
            if (StringUtils.isNotBlank(telNumber)) {
                userToUpdate.setTelephoneNumber(telNumber);
            }

            String description = getDataBeanDescription(jsonObject);
            if (StringUtils.isNotBlank(description)) {
                userToUpdate.setDescription(description);
            }

            String zip = getDataBeanZip(jsonObject);
            if (StringUtils.isNotBlank(zip)) {
                userToUpdate.setPostalCode(zip);
            }
            String address = getDataBeanAddress(jsonObject);
            if (StringUtils.isNotBlank(address)) {
                userToUpdate.setStreet(address);
            }
            String city = getDataBeanCity(jsonObject);
            if (StringUtils.isNotBlank(city)) {
                userToUpdate.setCity(city);
            }

            int idZone = getDataBeanZone(jsonObject);
            if (idZone > 0) {
                Zone zone = zoneDao.findById(idZone);
                if (zone != null) {
                    userToUpdate.setEmployeetype(zone.getIntituleZoneCommercial());
                }
            }

            if (leavingDate != null) {
                userToUpdate.setIsInactive(true);
                userToUpdate.setUserpassword(Utils.generatePasswordFromDeparture());
                // Toujours vérifier dans former si l'user est déjà créé dedans
                People userFormer = Utils.ldapGetFormerPeopleByUid(formerPeopleDao, declaration.getUidUser());
                if (userFormer == null)
                    formerPeopleDao.addUser(userToUpdate);
                else
                    peopleDao.updateUser(userToUpdate);
            } else
                peopleDao.updateUser(userToUpdate);

            message = "Update user in ldap with uid=" + userToUpdate.getUid();
            log.debug(getLogMessage());
            result = true;
        } catch (Exception e) {
            message = "Error when executing LdapPeopleModification: " + e.getMessage();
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

