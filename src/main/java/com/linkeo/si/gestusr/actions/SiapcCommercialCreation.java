package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Date;

/**
 * Created by wfarhat on 13/05/2015.
 */

@Repository
//TODO Classe Specifique Commercial : voir comment gérer les autres jobs
public class SiapcCommercialCreation extends AbstractAction implements CreateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanIdCDS, GestusrConstants.declarationDataBeanIdCDZ, GestusrConstants.declarationDataBeanDateBeginLinkeo};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private CommercialDao commercialDao;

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
        if (declaration != null) {
            uid = declaration.getUidUser();
            if (StringUtils.isNotBlank(uid)) {
                Commercial commercial = new Commercial();
                commercial.setUidCommercial(uid);
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String idZone = jsonObject.getString(GestusrConstants.declarationDataBeanZone);
                if (StringUtils.isNotBlank(idZone) && StringUtils.isNumeric(idZone)) {

                    JobsList jobByName = JobsList.valueOf(jsonObject.getString(GestusrConstants.declarationDataBeanJob));
                    if (jobByName != null && jobByName.getIdRole() != null) {
                        commercial.setCommercialRole(jobByName.getIdRole());
                        commercial.setCommercialProfil(jobByName.isHome() ? 2 /*mixte*/ : 3 /*chasseur*/);
                    }
                    String idCDS = jsonObject.getString(GestusrConstants.declarationDataBeanIdCDS);
                    if (idCDS == null || !StringUtils.isNumeric(idCDS)) {
                        commercial.setCds(null);
                    } else if (jobByName.isHome()) {
                        commercial.setCds(Integer.parseInt(idCDS));
                    }
                    if(jsonObject.containsKey(GestusrConstants.declarationDataBeanIdCDZ)) {
                        String idCDZ = jsonObject.getString(GestusrConstants.declarationDataBeanIdCDZ);
                        if (idCDZ == null || !StringUtils.isNumeric(idCDZ)) {
                            commercial.setCdz(null);
                        } else if (jobByName.isHome()) {
                            commercial.setCdz(Integer.parseInt(idCDZ));
                        }
                    }
                    commercial.setZone(Integer.parseInt(idZone));
                    commercial.setPriorite(4);

	                Date dateEntree = null;
	                String dateEntreeAsStr = jsonObject.getString(GestusrConstants.declarationDataBeanDateBeginLinkeo);
					if (StringUtils.isNotBlank(dateEntreeAsStr)) {
						dateEntree = DateUtils.parseDate(dateEntreeAsStr);
					}
	                if (dateEntree == null) {
		                dateEntree = declaration.getDateCreation();
	                }
	                commercial.setDateArrivee(new java.sql.Date(dateEntree.getTime()));
                    commercial.setNouvelleRem(new java.sql.Date(DateUtils.getQuarterStart(DateUtils.extractQuarter(dateEntree), DateUtils.extractYear(dateEntree)).getTime()));
                    try {
                        commercialDao.save(commercial);
                        result = true;
                        message = "success add commercial to siapc";
                    } catch (Exception e) {
                        message = "Error when executing add commercial: " + e.getMessage();
                        log.error(message, e);
                        result = false;
                    }
                } else {

                    message = "Error idZone format when executing " + this.getClass().getName();
                    log.error(message);
                    result = false;
                }

            } else {
                message = "Error uid when executing " + this.getClass().getName();
                log.error(message);
                result = false;
            }

        } else {
            log.error("load declaration with id " + idDeclaration + " ---->failed");
            message = "Error getting declaration";
            result = false;
        }
    }


}
