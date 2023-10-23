package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.RestCasClientService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;

@Repository
public class DemoCrmUtilisateurCreation extends AbstractAction implements CreateUserAction {
    private static final String WS_INSERT_UTILISATEUR = "/ws/InsertUtilisateur";
    private final int priority = 80;
    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    private DeclarationService declarationService;

    @Autowired
    private JobService jobService;

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanPays, GestusrConstants.declarationDataBeanJob};

    public String[] getParams() {
        return params;
    }

    @Override
    public int getPriority() {
        return this.priority;
    }

    @Override
    public void execute() {
        result = false;
        try {
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                message = "Error getting declaration";
                log.error(getLogMessage());
                return;
            }
            if (StringUtils.isBlank(declaration.getUidUser())) {
                throw new IllegalArgumentException("Declaration#" + declaration.getId() + " cannot have empty uidUser value");
            }
            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            if (!jobByName.isCrmUser()) {
                message = "DemoCrmUtilisateurCreation : Skipping : uid#" + declaration.getUidUser() + " non-crm user";
                log.error(getLogMessage());
                result = true;
                return;
            }
            CrmUtilisateur crmUtilisateur = crmUtilisateurDao.findByUidUtilisateur(declaration.getUidUser());
            if (crmUtilisateur == null) {
                message = "Error when getting crmUser : crmUser#" + crmUtilisateur.getUidUtilisateur() + " does not exist";
                log.error(getLogMessage());
                return;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            String serializedJsonCrmUtilisateur = JSONObject.fromObject(crmUtilisateur).toString();
            ResponseEntity response = RestCasClientService.executePostUrl(WS_CRM_DEMO_URL + WS_INSERT_UTILISATEUR, serializedJsonCrmUtilisateur, this.getLogPrefix());
            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                showError("#DemoCommercialCreation declaration by Id create " + idDeclaration + " error:" + response.getBody());
            } else {
                message = "Demo crm user creation: success";
                log.info(getLogMessage());
            }
            // non bloquant
            result = true;
        } catch (Exception ex) {
            message = "Error when creating demo-crm-user: " + ex.getMessage();
            log.error(getLogMessage(), ex);
        }

    }
}
