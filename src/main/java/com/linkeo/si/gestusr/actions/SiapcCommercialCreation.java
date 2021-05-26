package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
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

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanJob, GestusrConstants.declarationDataBeanIdCDS, GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateBeginLinkeo};

    public String[] getParams() {
        return params;
    }

    @Autowired
    private CommercialDao commercialDao;

    @Autowired
    private ZoneDao zoneDao;

    @Autowired
    private BureauDao bureauDao;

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
            Zone zoneToUpdate = null;
            Bureau bureauToUpdate = null;

            uid = declaration.getUidUser();
            if (StringUtils.isNotBlank(uid)) {
                Commercial commercial = new Commercial();
                commercial.setUidCommercial(uid);
                JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                String idZone = jsonObject.getString(GestusrConstants.declarationDataBeanZone);
                if (StringUtils.isNotBlank(idZone) && StringUtils.isNumeric(idZone)) {
                    commercial.setZone(Integer.parseInt(idZone));

                    String idCDS = jsonObject.getString(GestusrConstants.declarationDataBeanIdCDS);
                    if (idCDS == null || !StringUtils.isNumeric(idCDS)) {
                        commercial.setCds(null);
                    } else {
                        commercial.setCds(Integer.parseInt(idCDS));
                    }
                    String idBureau = jsonObject.getString(GestusrConstants.declarationDataBeanIdBureau);
                    if (idBureau == null || !StringUtils.isNumeric(idBureau)) {
                        commercial.setBureau(null);
                        commercial.setCds(null);
                    } else {
                        commercial.setBureau(Integer.parseInt(idBureau));
                    }

                    JobsList jobByName = JobsList.getJobByName(jsonObject.getString(GestusrConstants.declarationDataBeanJob));
                    if (jobByName != null && jobByName.getIdRole() != null) {
                        commercial.setCommercialRole(jobByName.getIdRole());
                        commercial.setCommercialProfil(jobByName.isTechnicoCommercial() ? 5 /*technicocommercial*/ : 4 /*commercial*/);

                        if (commercial.getZone() > 0 && jobByName.equals(JobsList.DR_FRANCE)) {
                            zoneToUpdate = zoneDao.findById(commercial.getZone());
                        }

                        if (commercial.getBureau() != null) {
                            Bureau b = bureauDao.findById(commercial.getBureau());
                            if (b != null) {
                                if (jobByName.equals(JobsList.DR_FRANCE) || jobByName.equals(JobsList.RB_FRANCE) || jobByName.equals(JobsList.RB_ADJOINT_FRANCE)) {
                                    bureauToUpdate = b;
                                } else {
                                    commercial.setCds(b.getIdResponsable());
                                }
                            }
                        }
                    }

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
                        log.debug(getLogPrefix() + " Saved into database " + commercial);
                        if (bureauToUpdate != null) {
                            if (jobByName.equals(JobsList.DR_FRANCE) || jobByName.equals(JobsList.RB_FRANCE)) {
                                bureauToUpdate.setIdResponsable(commercial.getIdCommercial());
                            } else if (jobByName.equals(JobsList.RB_ADJOINT_FRANCE)) {
                                bureauToUpdate.setIdResponsableAdjoint(commercial.getIdCommercial());
                            }
                            bureauDao.save(bureauToUpdate);
                            log.debug(getLogPrefix() + " Updated " + bureauToUpdate);
                        }
                        if (zoneToUpdate != null) {
                            zoneToUpdate.setIdResponsable(commercial.getIdCommercial());
                            zoneDao.save(zoneToUpdate);
                            log.debug(getLogPrefix() + " Updated " + zoneToUpdate);
                        }
                        result = true;
                        message = "success add commercial to siapc";
                    } catch (Exception e) {
                        message = "Error when executing add commercial: " + e.getMessage();
                        log.error(getLogMessage(), e);
                        result = false;
                    }
                } else {

                    message = "Error idZone format when executing " + this.getClass().getName();
                    log.error(getLogMessage());
                    result = false;
                }

            } else {
                message = "Error uid when executing " + this.getClass().getName();
                log.error(getLogMessage());
                result = false;
            }

        } else {
            message = "Error getting declaration";
            log.error(getLogMessage());
            result = false;
        }
    }


}
