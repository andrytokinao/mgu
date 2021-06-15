package com.linkeo.si.gestusr.actions;

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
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
public class SiapcCrmUtilisateurCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanPays};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private PeopleDao peopleDao;

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    private DeclarationService declarationService;

    @Override
    public void execute() {

        String lastName;
        String firsName;
        log.info("begin execution  action " + this.getClass().getName());
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null && declaration.getUidUser() != null) {
            People people = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
            if (people == null) {
                message = "Error  when execute addCrmUtilisateur: uid user " + declaration.getUidUser() + " n'existe pas dans LDAP";
                log.error(getLogMessage());
                result = false;
                return;
            }
            CrmUtilisateur crmUtilisateur = new CrmUtilisateur();
            crmUtilisateur.setUidUtilisateur(people.getUid());
            try {
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                lastName = people.getLastName();
                firsName = people.getFirstName();

                crmUtilisateur.setLastName(lastName);
                crmUtilisateur.setFirstName(firsName);
                crmUtilisateur.setPseudoUtilisateur(firsName + " " + lastName);

                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()) && StringUtils.isNumeric(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString())) {
                    crmUtilisateur.setIdZone(Integer.parseInt(jsonObject.get(GestusrConstants.declarationDataBeanZone).toString()));
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString())) {
                    crmUtilisateur.setMobile(jsonObject.get(GestusrConstants.declarationDataBeanTelLinkeo).toString());
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString())) {
                    crmUtilisateur.setCodePostal(jsonObject.get(GestusrConstants.declarationDataBeanZip).toString());
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString())) {
                    crmUtilisateur.setAdresse(jsonObject.get(GestusrConstants.declarationDataBeanAddress).toString());
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString())) {
                    crmUtilisateur.setVille(jsonObject.get(GestusrConstants.declarationDataBeanCity).toString());
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString())) {
                    crmUtilisateur.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanLinkeoMail).toString());
                }
                if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanPays).toString())) {
                    crmUtilisateur.setPays(jsonObject.get(GestusrConstants.declarationDataBeanPays).toString());
                }
                crmUtilisateur.setActif((byte) 1);
                try {
                    crmUtilisateurDao.save(crmUtilisateur);
                    result = true;
                    message = "Execute add user to siApc - CrmUtilisateur : success";
                } catch (Exception e) {
	                message = "Error  when execute addCrmUtilisateur: " + e.getMessage();
	                log.error(getLogMessage(), e);
                    result = false;
                }

            } catch (Exception e) {
                message = "Error getting uidUser when executing " + this.getClass().getName() + ": " + e.getMessage();
                log.error(getLogMessage(), e);
                result = false;
            }

        } else {
            message = "Error getting declaration";
            log.error(getLogMessage());
            result = false;
        }
    }

}
