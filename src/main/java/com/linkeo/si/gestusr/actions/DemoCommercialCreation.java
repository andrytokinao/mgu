package com.linkeo.si.gestusr.actions;

import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import net.sf.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanJob;

public class DemoCommercialCreation extends AbstractAction implements CreateUserAction {

    private final int priority = 80;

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
    private DeclarationService declarationService;

    public CommercialDao getCommercialDao() {
        return commercialDao;
    }

    public void setCommercialDao(CommercialDao commercialDao) {
        this.commercialDao = commercialDao;
    }

    @Override
    public void execute() throws Exception {
        log.info("Begin execution action DemoCommercialCreation");
        JSONObject jsonObject = JSONObject.fromObject(donneesAction);

        String typeResponsable;
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            Job jobByName = jobService.findByName(getDataBeanJob(jsonObject));
            String uid = declaration.getUidUser();
            Commercial commercial = commercialDao.findByUidCommercial(uid) ;
            if (commercial==null) {
                throw new Exception("Create demo crm-user : failure: uid " + declaration.getUidUser() + " does not exist");
            }
            log.info("APPEL ws crm url: /ws/CreerCommercial ");
            System.out.println(commercial);

//            if (StringUtils.isNotBlank(uid)) {
//                if (jobByName == null)
//                    return;
//
//                if (jobByName.isCommercialUser()) {
//                    typeResponsable = jobByName.getTypeResponsable();
//                    Commercial commercial = new Commercial();
//                    commercial.setUidCommercial(uid);
//                    int idZone = getDataBeanZone(jsonObject);
//                    if (idZone > 0) {
//                        commercial.setZone(idZone);
//
//                        String idCDS = jsonObject.getString(GestusrConstants.declarationDataBeanIdCDS);
//                        if (idCDS == null || !StringUtils.isNumeric(idCDS)) {
//                            commercial.setCds(null);
//                        } else {
//                            commercial.setCds(Integer.parseInt(idCDS));
//                        }
//                        int idBureau = getDataBeanIdBureau(jsonObject);
//                        if (idBureau == 0) {
//                            commercial.setBureau(null);
//                            commercial.setCds(null);
//                        } else {
//                            commercial.setBureau(idBureau);
//                        }
//
//                        if (jobByName.getIdRole() != null) {
//                            commercial.setCommercialRole(jobByName.getIdRole());
//                            commercial.setCommercialProfil(jobByName.getProfilCommerciale());
//
//                            if (commercial.getZone() > 0 && StringUtils.equalsIgnoreCase(typeResponsable, GestusrConstants.DIRECTEUR_REGIONAL)) {
//                                zoneToUpdate = zoneDao.findById(commercial.getZone());
//                            }
//
//                            if (commercial.getBureau() != null) {
//                                Bureau b = bureauDao.findById(commercial.getBureau());
//                                if (b != null) {
//                                    if (Utils.isAnyOf(typeResponsable, GestusrConstants.DIRECTEUR_REGIONAL, GestusrConstants.RESPONSABLE_BUREAU, GestusrConstants.RESPONSABLE_BUREAU_ADJOINT)) {
//                                        bureauToUpdate = b;
//                                    } else {
//                                        commercial.setCds(b.getIdResponsable());
//                                    }
//                                }
//                            }
//                        }
//
//                        commercial.setPriorite(4);
//
//                        Date dateEntree = null;
//                        String dateEntreeAsStr = jsonObject.getString(GestusrConstants.declarationDataBeanDateBeginLinkeo);
//                        if (StringUtils.isNotBlank(dateEntreeAsStr)) {
//                            dateEntree = DateUtils.parseDate(dateEntreeAsStr);
//                        }
//                        if (dateEntree == null) {
//                            dateEntree = declaration.getDateCreation();
//                        }
//                        commercial.setDateArrivee(new java.sql.Date(dateEntree.getTime()));
//                        commercial.setNouvelleRem(new java.sql.Date(DateUtils.getQuarterStart(DateUtils.extractQuarter(dateEntree), DateUtils.extractYear(dateEntree)).getTime()));
//                        try {
//                            commercialDao.save(commercial);
//                            log.debug(getLogPrefix() + " Saved into database " + commercial);
//                            if (bureauToUpdate != null) {
//                                if (Utils.isAnyOf(typeResponsable, GestusrConstants.DIRECTEUR_REGIONAL, GestusrConstants.RESPONSABLE_BUREAU)) {
//                                    bureauToUpdate.setIdResponsable(commercial.getIdCommercial());
//                                } else if (Utils.isAnyOf(typeResponsable, GestusrConstants.RESPONSABLE_BUREAU_ADJOINT)) {
//                                    bureauToUpdate.setIdResponsableAdjoint(commercial.getIdCommercial());
//                                }
//                                bureauDao.save(bureauToUpdate);
//                                log.debug(getLogPrefix() + " Updated " + bureauToUpdate);
//                            }
//                            if (zoneToUpdate != null) {
//                                zoneToUpdate.setIdResponsable(commercial.getIdCommercial());
//                                zoneDao.save(zoneToUpdate);
//                                log.debug(getLogPrefix() + " Updated " + zoneToUpdate);
//                            }
//                            result = true;
//                            message = "success add commercial to siapc";
//                        } catch (Exception e) {
//                            message = "Error when executing add commercial: " + e.getMessage();
//                            log.error(getLogMessage(), e);
//                            result = false;
//                        }
//                    } else {
//
//                        message = "Error idZone format when executing " + this.getClass().getName();
//                        log.error(getLogMessage());
//                        result = false;
//                    }
//                } else {
//                    message = "SiapcCommercialCreation : Skipping : uid#" + uid + " non-commercial user";
//                    result = true;
//                }
//            } else {
//                message = "Error uid when executing " + this.getClass().getName();
//                log.error(getLogMessage());
//                result = false;
//            }
        } else {
            message = "Error getting declaration";
            log.error(getLogMessage());
            result = false;
        }
    }


}
