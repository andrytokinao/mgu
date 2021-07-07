package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.BureauDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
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
//TODO Classe Specifique Commercial : voir comment gérer les autres jobs
public class SiapcCommercialModification extends AbstractAction implements DepartUserAction, UpdateUserAction {
    protected Logger log = LoggerFactory.getLogger(this.getClass());

    private String[] params = {GestusrConstants.declarationDataBeanZone, GestusrConstants.declarationDataBeanJob,
            GestusrConstants.declarationDataBeanIdCDS, GestusrConstants.declarationDataBeanIdBureau, GestusrConstants.declarationDataBeanDateLeavingLinkeo};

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

    @Autowired
    private JobService jobService;


    public CommercialDao getCommercialDao() {
        return commercialDao;
    }

    public void setCommercialDao(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    @Override
    public void execute() {
        log.info("begin execution  action SiapcCommercialModification");
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            String uid = declaration.getUidUser();
            if (StringUtils.isNotBlank(uid)) {
                List<Commercial> commercials = commercialDao.findByProperty("uidCommercial", uid);
                if (!commercials.isEmpty() && commercials.get(0) != null) {
                    Commercial commercial = commercials.get(0);
                    JSONObject jsonObject = JSONObject.fromObject(donneesAction);
                    String idZone = jsonObject.getString(GestusrConstants.declarationDataBeanZone);
                    if (StringUtils.isNotEmpty(idZone) && StringUtils.isNumeric(idZone)) {
	                    final java.sql.Date dateChangement = new java.sql.Date(declaration.getDateTraitement() != null ? declaration.getDateTraitement().getTime() : new Date().getTime());

                        Job jobByName = jobService.findByName(jsonObject.getString(GestusrConstants.declarationDataBeanJob));

	                    // cds
	                    String idCDS = jsonObject.optString(GestusrConstants.declarationDataBeanIdCDS);
                        final Integer prevIdCds = commercial.getCds();
	                    if (StringUtils.isBlank(idCDS) || !StringUtils.isNumeric(idCDS)) {
                            commercial.setCds(null);
                        } else {
                            commercial.setCds(Integer.parseInt(idCDS));
                        }
                        if (prevIdCds != null && !prevIdCds.equals(commercial.getCds())) {
	                        commercial.setCdsPrecedent(prevIdCds);
	                        commercial.setDateChangementCds(dateChangement);
                        }

                        String idBureau = jsonObject.optString(GestusrConstants.declarationDataBeanIdBureau);
                        final Integer prevIdBureau = commercial.getBureau();
	                    if (StringUtils.isBlank(idBureau ) || !StringUtils.isNumeric(idBureau)) {
                            commercial.setBureau(null);
                            commercial.setCds(null);
                        } else {
                            commercial.setBureau(Integer.parseInt(idBureau));
                        }
                        if (prevIdBureau != null && !prevIdBureau.equals(commercial.getBureau())) {
                            commercial.setBureauPrecedent(prevIdBureau);
                            commercial.setDateChangementBureau(dateChangement);
                        }

                        // zone
                        final Integer prevIdZone = commercial.getZone();
                        commercial.setZone(Integer.parseInt(idZone));
                        if (prevIdZone != null && !prevIdZone.equals(commercial.getZone())) {
                            commercial.setZonePrecedente(prevIdZone);
                            commercial.setDateChangementZone(dateChangement);
                        }

                        if (jobByName != null && jobByName.getIdRole() != null) {
                            // role
                            final Integer prevIdRole = commercial.getCommercialRole();
                            commercial.setCommercialRole(jobByName.getIdRole());
                            if (prevIdRole != null && !prevIdRole.equals(commercial.getCommercialRole())) {
                                commercial.setRolePrecedent(prevIdRole);
                                commercial.setDateChangementRole(dateChangement);
                            }

                            final Integer prevIdProfil = commercial.getCommercialProfil();
                            commercial.setCommercialProfil(jobByName.getProfilCommerciale());
                            if (prevIdProfil != null && !prevIdProfil.equals(commercial.getCommercialProfil())) {
                                commercial.setProfilPrecedent(prevIdProfil);
                            }

                            if (commercial.getZone() > 0 && jobByName.equals(jobService.findByName("DR_FRANCE"))) {
                                Zone zoneToUpdate = zoneDao.findById(commercial.getZone());
                                if (zoneToUpdate != null) {
                                    zoneToUpdate.setIdResponsable(commercial.getIdCommercial());
                                    zoneDao.save(zoneToUpdate);
                                    log.debug(getLogPrefix() + " Updated " + zoneToUpdate);
                                }
                            }

                            if (commercial.getBureau() != null) {
                                Bureau b = bureauDao.findById(commercial.getBureau());
                                if (b != null) {
                                    if (Utils.isAnyOf(jobByName.getJobName(), "DR_FRANCE","RB_FRANCE")) {
                                        b.setIdResponsable(commercial.getIdCommercial());
                                        bureauDao.save(b);
                                        log.debug(getLogPrefix() + " Updated " + b);
                                    } else if (Utils.isAnyOf(jobByName.getJobName(), "RB_ADJOINT_FRANCE")) {
                                        b.setIdResponsableAdjoint(commercial.getIdCommercial());
                                        bureauDao.save(b);
                                        log.debug(getLogPrefix() + " Updated " + b);
                                    } else {
                                        commercial.setCds(b.getIdResponsable());
                                        if (prevIdCds != null && !prevIdCds.equals(commercial.getCds())) {
                                            commercial.setCdsPrecedent(prevIdCds);
                                            commercial.setDateChangementCds(dateChangement);
                                        }
                                    }
                                }
                            }
                        }

                        String leavingDate = jsonObject.get(GestusrConstants.declarationDataBeanDateLeavingLinkeo).toString();
                        if (StringUtils.isNotBlank(leavingDate) && !StringUtils.equalsIgnoreCase(leavingDate, "null")) {
                            Date date = DateUtils.parseDate(leavingDate, "yyyy-MM-dd'T'HH:mm:ssz");
                            if (date == null) {
                                // it seems that arrivalDate is not formatted properly. Let's try with predefined formats...
                                date = DateUtils.parseDate(leavingDate);
                            }
                            if (date != null) {
                                java.sql.Date sqlDate = new java.sql.Date(date.getTime());
                                commercial.setDateDepart(sqlDate);
                            }
                        }

                        try {
                            commercialDao.update(commercial);
                            result = true;
                            message = "success modify commercial to siApc";
                            log.info(getLogMessage());
                        } catch (Exception e) {
                            message = "Error when executing modify commercial: " + e.getMessage();
                            log.error(getLogMessage(), e);
                            result = false;
                        }
                    } else {

                        message = "Error idZone format when executing " + this.getClass().getName();
                        log.error(getLogMessage());
                        result = false;
                    }
                } else {
                    result = true;
                    message = "no commercial to modify to siApc";
                    log.info(getLogMessage());
                }
            } else {
                message = "Error getting uidUser when executing " + this.getClass().getName();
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
