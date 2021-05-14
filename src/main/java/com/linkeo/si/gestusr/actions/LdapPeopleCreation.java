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
            GestusrConstants.declarationDataBeanPassword, GestusrConstants.declarationDataBeanDateBeginLinkeo};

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
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        People p = new People();
        Zone zone;

        p.setOu(GestusrConstants.ouCommerciaux);
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()) && StringUtils.isNumeric(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString())) {
                zone = zoneDao.findById(Integer.parseInt(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()));
                if (zone != null) {
                    p.setEmployeetype(zone.getIntituleZoneCommercial());
                    String lastName = jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString().trim();
                    String firstName = jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString().trim();
                    if (StringUtils.isNotBlank(firstName) || StringUtils.isNotBlank(lastName)) {
                        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                        if (declaration == null) {
                            message = "Error when execute " + this.getClass().getSimpleName() + ": declaration n'existe pas";
                            log.error(getLogMessage());
                            result = false;
                            return;
                        }
                        String uid = declaration.getUidUser().toLowerCase();
                        if (StringUtils.isEmpty(uid)) {
                            message = "Error when execute " + this.getClass().getSimpleName() + ": uid declaration vide";
                            log.error(getLogMessage());
                            result = false;
                            return;
                        }
                        if (Utils.isUidExistsInLDAP(peopleDao, uid)) {
                            message = "Error when execute " + this.getClass().getSimpleName() + ": uid existe déjà dans LDAP";
                            log.error(getLogMessage());
                            result = false;
                            return;
                        }
                        p.setUid(uid);
                        p.setDisplayName(firstName + " " + lastName);
                        p.setLastName(lastName);
                        p.setFirstName(firstName);

                        String password = Utils.decrypt(jsonObject.get(GestusrConstants.declarationDataBeanPassword).toString());
                        p.setUserpassword(password);

                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString(), "null")) {
                            p.setTelephoneNumber(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString().trim());
                        }

                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString(), "null")) {
                            p.setPostalCode(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString().trim());
                        }
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString(), "null")) {
                            p.setStreet(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString().trim());
                        }
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString().trim()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString(), "null")) {
                            p.setCity(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString().trim());
                        }
                        peopleDao.addUser(p);

                        message = "Add user to ldap with uid=" + p.getUid();
                        result = true;
                        log.debug(getLogMessage());
                        try {
                            Thread.sleep(750L); // milliseconds
                        } catch (InterruptedException ignored) {
                        }
                    } else {
                        message = "Error when execute " + this.getClass().getSimpleName() + ": firstName and lastName should be mentioned";
                        log.error(getLogMessage());
                        result = false;
                    }
                } else {
                    message = "Error when execute " + this.getClass().getSimpleName() + ": zone with id " + jsonObject.get(GestusrConstants.declarationDataBeanZone).toString() + " not found";
                    log.error(getLogMessage());
                    result = false;
                }
            }
        } catch (Exception e) {
            message = "Error  when execute " + this.getClass().getSimpleName() + ": " + e.getMessage();
            log.error(getLogMessage(), e);
            result = false;
        } finally {
            log.debug(getLogPrefix() + " Action " + this.getClass().getSimpleName() + ": " + (result ? "success" : "failure"));
        }
    }
}
