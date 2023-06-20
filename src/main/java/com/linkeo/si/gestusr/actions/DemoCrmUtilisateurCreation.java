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
import org.apache.http.client.CookieStore;
import org.apache.http.config.Lookup;
import org.apache.http.cookie.CookieSpecProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;

@Repository
public class DemoCrmUtilisateurCreation extends AbstractAction implements CreateUserAction{

    private final int priority = 80;

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Autowired
    private DeclarationService declarationService;


    @Autowired
    private JobService jobService;

    private Map<String, Lookup<CookieSpecProvider>> cookieSpecProviders = new HashMap<String, Lookup<CookieSpecProvider>>();
    private Map<String, CookieStore> cookieStores = new HashMap<String, CookieStore>();

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo,
            GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity,
            GestusrConstants.declarationDataBeanLinkeoMail, GestusrConstants.declarationDataBeanPays, GestusrConstants.declarationDataBeanJob};

    public String[] getParams() {
        return params;
    }


    @Override
    public void execute() {
        try{
            JSONObject jsonObject = JSONObject.fromObject(donneesAction);
            Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration == null){
                message = "Error getting declaration";
                log.error(getLogMessage());
                result = false;
            }

            if (StringUtils.isBlank(declaration.getUidUser())) {
                throw new IllegalArgumentException("Declaration#" + declaration.getId() + " cannot have empty uidUser value");
            }

            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            if(!jobByName.isCrmUser()){
                message = "SiapcCrmUtilisateurCreation : Skipping : uid#" + declaration.getUidUser() + " non-crm user";
                log.error(getLogMessage());
                result = true;
            }

            CrmUtilisateur crmUtilisateur = crmUtilisateurDao.findByUidUtilisateur(declaration.getUidUser()); //on recherche l'utilisateur dans table crmutilisateur

            if(crmUtilisateur ==null){ //si non trouvé, erreur
                throw new Exception("Error when getting crmUser : crmUser "+crmUtilisateur.getUidUtilisateur()+" does not exist");
            }


            //Appel de l'api
            String wsurl = "http://localhost:8083/crm/ws/InsertUtilisateur";


            RestTemplate restTemplate = new RestTemplate();
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

//            String t = "{\"uidUtilisateur\":\"grasoanaivo\",\"pseudoUtilisateur\": \"brian\"}";
            String serializedJsonCrmUtilisateur = JSONObject.fromObject(crmUtilisateur).toString();

            //ResponseEntity responseEntity = RestCasClientService.executeGetUrl(wsurl, this.getLogPrefix());
            ResponseEntity responseEntity = RestCasClientService.executePostUrl(wsurl, serializedJsonCrmUtilisateur,this.getLogPrefix());
            log.info("resobse body " ,responseEntity.getBody().toString());
        }catch(Exception ex){
            message = "Error when creating demo-crm-user: " + ex.getMessage();
            log.error(getLogMessage(), ex);
            result = false;
        }

    }


}
