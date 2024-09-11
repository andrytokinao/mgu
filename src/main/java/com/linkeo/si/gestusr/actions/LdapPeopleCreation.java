package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.SambaAccountFlags;
import com.linkeo.si.gestusr.utils.Utils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanCity;
import static com.linkeo.si.gestusr.utils.Utils.hashPassword;

/**
 * Created by wfarhat on 13/05/2015.
 */
@Repository
public class LdapPeopleCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    public int getPriority() {
        return 10;
    }

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanDateBeginLinkeo,
            GestusrConstants.declarationDataBeanUidNumber, GestusrConstants.declarationDataBeanGidNumber, GestusrConstants.declarationDataBeanHomeDirectory};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private ZoneDao zoneDao;

    @Autowired
    private DeclarationService declarationService;

    @Override
    public void execute() {
        People p = new People();
        Zone zone;

        p.setOu(GestusrConstants.ouCommerciaux);
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            int idZone = getDataBeanZone(jsonObject);
            if (idZone > 0) {
                zone = zoneDao.findById(idZone);
                if (zone != null) {
                    p.setEmployeetype(zone.getIntituleZoneCommercial());
                }
            }

            String lastName = getDataBeanLastName(jsonObject);
            String firstName = getDataBeanFirstName(jsonObject);
            if (StringUtils.isNotBlank(firstName) || StringUtils.isNotBlank(lastName)) {
                Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                if (declaration == null) {
                    message = "Error when executing " + this.getClass().getSimpleName() + ": declaration does not exist";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }

                String uid = declaration.getUidUser().toLowerCase();
                if (StringUtils.isEmpty(uid)) {
                    message = "Error when executing " + this.getClass().getSimpleName() + ": uid declaration empty";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                if (Utils.isUidExistsInLDAP(peopleDao, uid)) {
                    message = "Error when executing " + this.getClass().getSimpleName() + ": uid already exists in LDAP";
                    log.error(getLogMessage());
                    result = false;
                    return;
                }
                p.setUid(uid);
                p.setDisplayName(firstName + " " + lastName);
                p.setLastName(lastName);
                p.setFirstName(firstName);

                String getLastUidNumber = "";
                String uidNumber = "";
                String sambaSID;
                String sambaPrimaryGroupSID;
                Declaration lastDeclaration = declarationService.findDeclarationByIdCreate(idDeclaration - 1);

                if(lastDeclaration != null){
                    JSONObject donnees = JSONObject.fromObject(lastDeclaration.getDonnees());
                    getLastUidNumber = getDataBeanUidNumber(donnees);
                }
                if (StringUtils.isBlank(getLastUidNumber) || getLastUidNumber == null) {
                    uidNumber = Utils.uidNumberFromRecentPeople(peopleDao, declarationService, declaration, this.idDeclaration);
                } else {
                    uidNumber = Long.toString(Long.parseLong(getLastUidNumber) + 1);
                }

                String newDonnees = Utils.addAttributDonnees(declaration.getDonnees(), People.UID_NUMBER, uidNumber);
                declaration.setDonnees(newDonnees);
                declarationService.update(declaration);
                p.setUidNumber(uidNumber);
                p.setGidNumber(GestusrConstants.DEFAULT_GID_NUMBER);
                sambaSID = Utils.makeSambaSID(GestusrConstants.SAMBA_SID_SERVER, uidNumber);
                sambaPrimaryGroupSID = Utils.makeSambaPrimaryGroupSID(GestusrConstants.SAMBA_SID_SERVER, GestusrConstants.DEFAULT_GID_NUMBER);

                // SambaSID -> SID server + UID user SID for domain SMB-QG
                p.setSambaSID(sambaSID);
                p.setSambaPrimaryGroupSID(sambaPrimaryGroupSID);
                log.info("uidNumber:" + p.getUidNumber() + ",gidNumber:" + p.getGidNumber());

                p.setHomeDirectory("/home/".concat(p.getUid()));

                p.setSambaAcctFlags(SambaAccountFlags.ENABLED.getValue()); // U:User / D:Disabled

                //Changera encore
                p.setSambaDomainName(GestusrConstants.DEFAULT_SAMBA_DOMAIN_NAME);

                // Timestamp linux
                long timestampSeconds = System.currentTimeMillis();
                p.setSambaPwdLastSet(String.valueOf(timestampSeconds));

                String password = getDataBeanDecryptedPassword(jsonObject);
                String hashedPwd;// hashedPwd for Samba Password
                if (password != null) {
                    p.setUserpassword(password);
                    hashedPwd = hashPassword(password);
                    p.setSambaNTPassword(hashedPwd);
                }

                String telNumber = getDataBeanTelLinkeo(jsonObject);
                if (StringUtils.isNotBlank(telNumber)) {
                    p.setTelephoneNumber(telNumber);
                }

                String zip = getDataBeanZip(jsonObject);
                if (StringUtils.isNotBlank(zip)) {
                    p.setPostalCode(zip);
                }
                String address = getDataBeanAddress(jsonObject);
                if (StringUtils.isNotBlank(address)) {
                    p.setStreet(address);
                }
                String city = getDataBeanCity(jsonObject);
                if (StringUtils.isNotBlank(city)) {
                    p.setCity(city);
                }
                peopleDao.addUser(p);
                try {
                    Thread.sleep(750L); // milliseconds
                } catch (InterruptedException ignored) {
                }
                People user = peopleDao.findByUid(p.getUid());
                if (user != null) {
                    message = "Add user to ldap with uid=" + p.getUid();
                    result = true;
                } else {
                    message = "Still not in LDAP";
                    result = false;
                }

                log.debug(getLogMessage());

            } else {
                message = "Error when executing " + this.getClass().getSimpleName() + ": firstName and lastName should be mentioned";
                log.error(getLogMessage());
                result = false;
            }
        } catch (Exception e) {
            message = "Error when executing " + this.getClass().getSimpleName() + ": " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        } finally {
            log.debug(getLogPrefix() + " Action " + this.getClass().getSimpleName() + ": " + (result ? "success" : "failure"));
        }
    }
}
