package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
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
import org.springframework.stereotype.Repository;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;

@Repository
public class CreationRdvDemo  extends AbstractAction implements CreateUserAction {

    private static final String WS_CREATE_RDV_DEMO = "/ws/CreateAppelAndRdv";
    private final int priority = 82;

    @Override
    public int getPriority() {
        return priority;
    }

    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanUid, GestusrConstants.declarationDataBeanDateOfarrivalParisTraing, GestusrConstants.declarationDataBeanDateBeginLinkeo, GestusrConstants.declarationDataBeanJob};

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


    @Override
    public void execute() throws Exception {
        result = false;
        try {
            log.info("#CreationRdvDemo : Begin execution action CreationRdvDemo");
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null) {
                showError("#CreationRdvDemo declaration by Id create " + idDeclaration + " not found");
                return;
            }
            if (StringUtils.isBlank(declaration.getUidUser())) {
                showError("#CreationRdvDemo : uidUser is blank in declaration");
                return;
            }
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            if (!jobByName.isCommercialUser()) {
                message = "#CreationRdvDemo : Skipping : uid#" + declaration.getUidUser() + " non-commercial user";
                log.error(getLogMessage());
                result = true;
                return;
            }
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity response = RestCasClientService.executePostUrl(WS_CRM_DEMO_URL + WS_CREATE_RDV_DEMO,donneesAction, this.getLogPrefix());
            if (response.getStatusCode().value() != 200 && response.getStatusCode().value() != 202) {
                showError("#CreationRdvDemo declaration by Id create " + idDeclaration + " error:" + response.getBody());
            } else {
                message = "#SUCESS Call CRM-WS to create crm RDV for #" + declaration.getUidUser() + " -- 7 rdvs created";
                log.info(getLogMessage());
            }
            // non bloquant
            result = true;
        } catch (Exception ex) {
            ex.printStackTrace();
            showError("#DemoCommercialCreation error when creating demo-crm-commercial: " + ex.getMessage());
        }
    }
}
