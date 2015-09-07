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
import org.apache.tapestry5.ioc.annotations.Inject;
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

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName, GestusrConstants.declarationDataBeanPersonalMail, GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,  GestusrConstants.declarationDataBeanDateBeginLinkeo};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private ZoneDao zoneDao;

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
        People p = new People();
        Zone zone;
        /*
         * fixme
         * ou doit être entré en paramètre : now it's taken from GestusrConstants
         */

        p.setOu(GestusrConstants.ouCommerciaux);
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()) && StringUtils.isNumeric(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString())) {
                zone = zoneDao.findById(Integer.parseInt(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()));
                if (zone != null) {
                    p.setEmployeetype(zone.getIntituleZoneCommercial());
                    if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString()) || StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())) {
                        String uid = Utils.generateUid(peopleDao, jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString(), jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setUid(uid.toLowerCase());
                        p.setDisplayName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString() + " " + jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setLastName(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                        p.setFirstName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString());
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString(), "null")) {
                            p.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString());
                        }
                        String firstName = jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString();
                        String lastName = jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString();
                        String arrivalDate = jsonObject.get(GestusrConstants.declarationDataBeanDateBeginLinkeo).toString();
                        p.setUserpassword(Utils.generatePassword(firstName, lastName, arrivalDate));
                        if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString()) && !StringUtils.equalsIgnoreCase(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString(), "null")) {
                            p.setTelephoneNumber(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString());
                        }
                        peopleDao.addUser(p);
                        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
                        declaration.setUidUser(p.getUid());
                        declarationService.updateDeclaration(declaration);
                        log.debug(message = "execute LdapPeopleCration : success");
                        message = "Add user to ldap with uid=" + p.getUid();
                        result = true;

                    } else {
                        log.error("Errror when execute LdapPeopleCration firstName and lastName should be mentioned");
                        message = "Errror when execute LdapPeopleCration firstName and lastName should be mentioned";
                        result = false;
                    }


                } else {
                    log.error("Errror when execute LdapPeopleCration : zone with id " + jsonObject.get(GestusrConstants.declarationDataBeanZone).toString() + " not found");
                    message = "Errror when execute LdapPeopleCration : zone with id " + jsonObject.get(GestusrConstants.declarationDataBeanZone).toString() + "not found";
                    result = false;
                }
            }
        } catch (Exception e) {
            log.error("Errror when execute LdapPeopleCration ");
            message = "Errror  when execute LdapPeopleCration";
            result = false;
        }

    }


}
