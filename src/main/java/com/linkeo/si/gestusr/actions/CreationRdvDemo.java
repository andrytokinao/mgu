package com.linkeo.si.gestusr.actions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dto.DemoRdvDTO;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.RestCasClientService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;

public class CreationRdvDemo  extends AbstractAction implements CreateUserAction {

    private final String wsUrl = Config.getEnv("crm.demo.urlBase", "http://si-demo.linkeo.com/crm");
//    private String wsurl = "http://localhost:8083/crm/ws/CreateAppelAndRdv";

    private final int priority = 82;

    @Override
    public int getPriority() {
        return priority;
    }

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanIdCDS,
            GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateBeginLinkeo};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private CommercialDao commercialDao;

    @Autowired
    private JobService jobService;

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao ;

    @Autowired
    private DeclarationService declarationService;

    public CommercialDao getCommercialDao() {
        return commercialDao;
    }

    public void setCommercialDao(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    private void showError(String message) {
        this.message = message;
        log.error(getLogMessage());
        result = false;
    }

    @Override
    public void execute() throws Exception {
        try {
            log.info("#CreationRdvDemo : Begin execution action CreationRdvDemo");
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                showError("#CreationRdvDemo declaration by Id create " + idDeclaration + " not found");
                return;
            }
            if (StringUtils.isBlank(declaration.getUidUser())) {
                showError("#CreationRdvDemo : uidUser is blank non-commercial user");
                return;
            }
            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            if (!jobByName.isCommercialUser()) {
                message = "#CreationRdvDemo : Skipping : uid#" + declaration.getUidUser() + " non-commercial user";
                log.error(getLogMessage());
                result = true;
            }
            CrmUtilisateur utilisateur = crmUtilisateurDao.findByUidUtilisateur(declaration.getUidUser());
            if (utilisateur == null) {
                showError("Create demo crm-commercial : failure: uid " + declaration.getUidUser() + " does not exist");
                result = false;
                return;
            }
            Commercial commercial = commercialDao.findByUidCommercial(declaration.getUidUser());
            if (commercial == null) {
                showError("Create demo crm-commercial : failure: uid " + declaration.getUidUser() + " does not exist");
                return;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ObjectMapper objectMapper = new ObjectMapper();
            DemoRdvDTO demoRdvDTO = new DemoRdvDTO(utilisateur.getIdUtilisateur(),commercial.getIdCommercial());
            String serializationMapperCommercial = objectMapper.writeValueAsString(demoRdvDTO);
            ResponseEntity responseEntity = RestCasClientService.executePostUrl(this.wsUrl+"/ws/CreateAppelAndRdv", serializationMapperCommercial, this.getLogPrefix());
            message = "#SUCESS Call CRM-WS to save Commercial #" + commercial.getUidCommercial() + " ----- " + responseEntity.getBody().toString();
            log.error(getLogMessage());
            result = true;
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("#DemoCommercialCreation error when creating demo-crm-commercial: " + ex.getMessage());
            return;
        }
    }
}