package com.linkeo.si.gestusr.actions;

import com.google.gson.Gson;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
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
public class SiapCommercialCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanIdCDS};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private CommercialDao commercialDao;

    @Inject
    @Autowired
    private DeclarationService declarationService;


    public CommercialDao getCommercialDao() {
        return commercialDao;
    }

    public void setCommercialDao(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    @Override
    public void init(Long idDeclaration, String jsonParameters) {
        this.idDeclaration = idDeclaration;
        this.donneesAction = jsonParameters;
    }

    @Override
    public void execute() {
        String uid;
        log.info("begin execution  action SiapcCommercialCreation");
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        Gson gson = new Gson();
        if (declaration != null) {
            uid = declaration.getUidUser();
            if (!StringUtils.equals(uid, null)) {
                Commercial commercial = new Commercial();
                commercial.setUidCommercial(uid);
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String idZone = jsonObject.getString(GestusrConstants.declarationDataBeanZone);
                if (!(StringUtils.equals(idZone, null)) && StringUtils.isNumeric(idZone)) {
                    String idCDS = jsonObject.getString(GestusrConstants.declarationDataBeanIdCDS);
                    if (!(StringUtils.equals(idCDS, null)) && StringUtils.isNumeric(idCDS)) {
                        commercial.setCds(Integer.parseInt(idCDS));
                    }
                    JobsList jobByName = JobsList.getJobByName(jsonObject.getString(GestusrConstants.declarationDataBeanJob));
                    if (jobByName != null && jobByName.getIdRole() != null) {
                        commercial.setCommercialRole(jobByName.getIdRole());
                    }
                    commercial.setZone(Integer.parseInt(idZone));
                    commercial.setPriorite(4);
                    try {
                        commercialDao.save(commercial);
                        result = true;
                        message = "success add commercial to siApc";
                    } catch (Exception e) {
                        log.error("Errror when executing add commercial");
                        message = "Errror when executing add commercial";
                        result = false;
                    }
                } else {

                    log.error("Errror idZone format when executing " + this.getClass().getName());
                    message = "Errror idZone format when executing " + this.getClass().getName();
                    result = false;
                }

            } else {
                log.error("Errror gettinguidUser when executing " + this.getClass().getName());
                message = "Errror gettinguidUser when executing " + this.getClass().getName();
                result = false;
            }

        } else {
            log.error("load declaration with id " + idDeclaration + " ---->failed");
            message = "Errror getting declaration";
            result = false;
        }
    }


}
