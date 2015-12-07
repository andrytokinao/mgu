package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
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
    private final int priority = 10;


    public int getPriority() {
        return priority;
    }

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private CommercialDao commercialDao;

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
                    if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString()) || StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())) {
                        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);

                        String uid = Utils.generateUid(commercialDao, jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString(), jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setUid(uid.toLowerCase());
                        p.setDisplayName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString() + " " + jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setLastName(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setFirstName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString());

                        p.setUserpassword(Utils.generatePassword());
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString(), "null")) {
                            p.setTelephoneNumber(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString());
                        }
                        peopleDao.addUser(p);

                        //Ajout du mail apres creation car bug dans API LDAP, le mail n'est pas persisté en création
                        p = peopleDao.findByUid(uid.toLowerCase());
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString(), "null")) {
                            p.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString());
                        }
                        peopleDao.updateUser(p);

                        declaration.setUidUser(p.getUid());
                        declarationService.update(declaration);
                        log.debug("execute LdapPeopleCreation : success");
                        message = "Add user to ldap with uid=" + p.getUid();
                        result = true;

                    } else {
                        message = "Error when execute LdapPeopleCreation firstName and lastName should be mentioned";
                        log.error(message);
                        result = false;
                    }


                } else {
                    message = "Error when execute LdapPeopleCreation : zone with id " + jsonObject.get(GestusrConstants.declarationDataBeanZone).toString() + "not found";
                    log.error(message);
                    result = false;
                }
            }
        } catch (Exception e) {
            message = "Error  when execute LdapPeopleCreation";
            log.error(message, e);
            result = false;
        }
    }
}
