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
                    String lastName = jsonObject.getString(GestusrConstants.declarationDataBeanLastName);
                    String firstName = jsonObject.getString(GestusrConstants.declarationDataBeanfirstName);
                    if (StringUtils.isNotBlank(lastName) || (StringUtils.isNotBlank(lastName))) {
                        String fullName = firstName + " " + lastName;
                        crmUtilisateur.setPseudoUtilisateur(fullName.trim());
                    } else {
                        crmUtilisateur.setPseudoUtilisateur(declaration.getUidUser());
                    }
                    String email = jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString();
                    if (StringUtils.isNotBlank(email)) {
                        crmUtilisateur.setEmail(email);
                    }
                    if (StringUtils.isNotBlank(firstName)) {
                        crmUtilisateur.setFirstName(firstName);
                    }
                    if (StringUtils.isNotBlank(lastName)) {
                        crmUtilisateur.setLastName(lastName);
                    }

                    String adress = jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString();
                    if (StringUtils.isNotBlank(adress)) {
                        crmUtilisateur.setAdresse(adress);
                    }

                    String city = jsonObject.get(GestusrConstants.declarationDataBeanCity).toString();
                    if (StringUtils.isNotBlank(city)) {
                        crmUtilisateur.setVille(city);
                    }

                    String zip = jsonObject.get(GestusrConstants.declarationDataBeanZip).toString();
                    if (StringUtils.isNotBlank(zip)) {
                        crmUtilisateur.setCodePostal(zip);
                    }

                    if (StringUtils.isNotBlank(adress) ||StringUtils.isNotBlank(city) || StringUtils.isNotBlank(zip) ) {
                        //Si l'adresse change, les données de géoloc doivent être réinitialisées. Un job CRM se charge de les remettre à jour
                        crmUtilisateur.setLatitude(null);
                        crmUtilisateur.setLongitude(null);
                    }

                    String telLinkeo = jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString();
                    if (StringUtils.isNotBlank(telLinkeo)) {
                        crmUtilisateur.setMobile(telLinkeo);
                    }

                    String pays = jsonObject.get(GestusrConstants.declarationDataBeanPays).toString();
                    if (StringUtils.isNotBlank(pays)) {
                        crmUtilisateur.setPays(pays);
                    }

                    String leavingDate = jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString();
                    if (StringUtils.isNotBlank(leavingDate) && !StringUtils.equalsIgnoreCase(leavingDate, "null")) {
                        Date dateDepartLinkeo = DateUtils.parseDate(leavingDate, "yyyy-MM-dd'T'HH:mm:ssz");
                        if (dateDepartLinkeo == null) {
                            // it seems that the date is not formatted properly. Let's try with predefined formats...
                            dateDepartLinkeo = DateUtils.parseDate(leavingDate);
                        }
                        Date currentDate = new Date();
                        if (dateDepartLinkeo.compareTo(currentDate) <= 0) {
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
