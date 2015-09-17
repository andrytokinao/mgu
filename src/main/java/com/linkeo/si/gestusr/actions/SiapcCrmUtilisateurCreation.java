package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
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
public class SiapcCrmUtilisateurCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());
    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanTelLinkeo
            , GestusrConstants.declarationDataBeanZip, GestusrConstants.declarationDataBeanAddress, GestusrConstants.declarationDataBeanCity, GestusrConstants.declarationDataBeanPersonalMail
            , GestusrConstants.declarationDataBeanfirstName, GestusrConstants.declarationDataBeanLastName};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private CrmUtilisateurDao crmUtilisateurDao;

    @Inject
    @Autowired
    private DeclarationService declarationService;

    public void setCrmUtilisateurDao(CrmUtilisateurDao crmUtilisateurDao) {
        this.crmUtilisateurDao = crmUtilisateurDao;
    }

    public CrmUtilisateurDao getCrmUtilisateurDao() {
        return crmUtilisateurDao;
    }

    @Override

    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {

        String uid;
        String lastName;
        String firsName;
        log.info("begin execution  action " + this.getClass().getName());
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            uid = declaration.getUidUser();
            if (!StringUtils.equals(uid, null)) {
                CrmUtilisateur crmUtilisateur = new CrmUtilisateur();
                crmUtilisateur.setUidUtilisateur(uid);
                try {
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                    lastName = jsonObject.getString(GestusrConstants.declarationDataBeanLastName);
                    firsName = jsonObject.getString(GestusrConstants.declarationDataBeanfirstName);
                    if (StringUtils.isNotBlank(lastName) || (StringUtils.isNotBlank(lastName))) {
                        crmUtilisateur.setPseudoUtilisateur(firsName + " " + lastName);
                    } else {
                        crmUtilisateur.setPseudoUtilisateur(uid);
                    }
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
                    if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString())) {
                        crmUtilisateur.setEmail(jsonObject.get(GestusrConstants.declarationDataBeanPersonalMail).toString());
                    }
                    if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString())) {
                        crmUtilisateur.setFirstName(jsonObject.get(GestusrConstants.declarationDataBeanfirstName).toString());
                    }
                    if (StringUtils.isNotBlank(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString())) {
                        crmUtilisateur.setLastName(jsonObject.get(GestusrConstants.declarationDataBeanLastName).toString());
                    }
                    crmUtilisateur.setActif((byte) 1);
                    try {
                        crmUtilisateurDao.save(crmUtilisateur);
                        result = true;
                        message = "Execute add user to siApc - CrmUtilisateur : success";
                    } catch (Exception e) {
                        log.error("Error when execute addCrmUtilisateur");
                        message = "Error  when execute addCrmUtilisateur";
                        result = false;
                    }

                } catch (Exception e) {
                    log.error("Error when extracting data from Json");
                    message = "Error gettinguidUser when executing " + this.getClass().getName();
                    result = false;
                }


            } else {
                log.error("Error gettinguidUser when executing " + this.getClass().getName());
                message = "Error gettinguidUser when executing " + this.getClass().getName();
                result = false;
            }

        } else {
            log.error("load declaration with id " + idDeclaration + " ---->failed");
            message = "Error getting declaration";
            result = false;
        }
    }

}
