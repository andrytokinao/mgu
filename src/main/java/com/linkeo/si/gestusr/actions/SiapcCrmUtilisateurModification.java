package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Created by wfarhat on 15/06/2015.
 */
@Repository
public class SiapcCrmUtilisateurModification extends AbstractAction implements DepartUserAction, UpdateUserAction {

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanAddress,
            GestusrConstants.declarationDataBeanCity, GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanDateLeavingLinkeo, GestusrConstants.declarationDataBeanPays};

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    private DeclarationService declarationService;

    public String[] getParams() {
        return params;
    }

    @Override
    public void execute() {

        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            CrmUtilisateur crmUtilisateur = null;
            List<CrmUtilisateur> crmUsers = crmUtilisateurDao.findByProperty("uidUtilisateur", declaration.getUidUser());
            if (!crmUsers.isEmpty()) {
                crmUtilisateur = crmUsers.get(0);
            }
            if (crmUtilisateur != null) {
                try {

                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                    String lastName = getDataBeanLastName(jsonObject);
                    String firstName = getDataBeanFirstName(jsonObject);
                    if (StringUtils.isNotBlank(lastName) || (StringUtils.isNotBlank(lastName))) {
                        String fullName = firstName + " " + lastName;
                        crmUtilisateur.setPseudoUtilisateur(fullName.trim());
                    } else {
                        crmUtilisateur.setPseudoUtilisateur(declaration.getUidUser());
                    }
                    String email = getDataBeanLinkeoEmail(jsonObject);
                    if (StringUtils.isNotBlank(email)) {
                        crmUtilisateur.setEmail(email);
                    }
                    if (StringUtils.isNotBlank(firstName)) {
                        crmUtilisateur.setFirstName(firstName);
                    }
                    if (StringUtils.isNotBlank(lastName)) {
                        crmUtilisateur.setLastName(lastName);
                    }

                    String address = getDataBeanAddress(jsonObject);
                    if (StringUtils.isNotBlank(address)) {
                        crmUtilisateur.setAdresse(address);
                    }

                    String city = getDataBeanCity(jsonObject);
                    if (StringUtils.isNotBlank(city)) {
                        crmUtilisateur.setVille(city);
                    }

                    String zip = getDataBeanZip(jsonObject);
                    if (StringUtils.isNotBlank(zip)) {
                        crmUtilisateur.setCodePostal(zip);
                    }

                    if (StringUtils.isNotBlank(address) ||StringUtils.isNotBlank(city) || StringUtils.isNotBlank(zip) ) {
                        //Si l'adresse change, les données de géoloc doivent être réinitialisées. Un job CRM se charge de les remettre à jour
                        crmUtilisateur.setLatitude(null);
                        crmUtilisateur.setLongitude(null);
                    }

                    String telNumber = getDataBeanTelLinkeo(jsonObject);
                    if (StringUtils.isNotBlank(telNumber)) {
                        crmUtilisateur.setMobile(telNumber);
                    }

                    String pays = getDataBeanPays(jsonObject);
                    if (StringUtils.isNotBlank(pays)) {
                        crmUtilisateur.setPays(pays);
                    }

                    Date leavingDate = getDataBeanDateLeavingLinkeo(jsonObject);
                    if (leavingDate != null) {
                        Date currentDate = new Date();
                        if (!leavingDate.after(currentDate)) {
                            //La date de départ est antérieure à la date actuelle, l'utilisateur est rendu inactif
                            crmUtilisateur.setActif((byte) 0);
                        }
                    }

                    crmUtilisateurDao.update(crmUtilisateur);
                    result = true;
                    message = "Execute modify user in siApc - CrmUtilisateur : success";
                    log.info(getLogMessage());
                } catch (Exception e) {
                    message = "Error when executing SiapcCrmUtilisateurModification: " + e.getMessage();
                    log.error(getLogMessage(), e);
                    result = false;
                }
            } else {
                message = "No user to modify in siApc - CrmUtilisateur with uid " + declaration.getUidUser() + " : success";
                result = true;
                log.info(getLogMessage());
            }
        } else {
            message = "Error getting declaration";
            log.error(getLogMessage());
            result = false;
        }
    }

    @Override
    public int getPriority() {
        return priority;
    }

}
