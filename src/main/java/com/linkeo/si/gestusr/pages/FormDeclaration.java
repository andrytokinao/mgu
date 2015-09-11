package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 02/09/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.*;
import org.apache.log4j.Logger;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.springframework.ldap.core.LdapTemplate;

import javax.naming.Name;
import java.util.ArrayList;
import java.util.List;

public class FormDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    private List<Zone> zones;

    private Zone selectedZone;

    @Persist
    private DeclarationDataBean declarationDataBean;

    private Declaration declaration;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private OrganisationDao organisationDao;

    @Inject
    private PeopleDao peopleDao;

    @Inject
    private CrmUtilisateurDao crmDao;

    @Inject
    private CommercialDao commercialDao;

    @Inject
    private SecurityService securityService;

    @Inject
    private LdapTemplate ldapTemplate;

    @Property
    @SessionState
    private boolean editFlag;

    private JobsList selectedJob;

    private List<JobsList> allJobs;

    private Commercial selectedCDS;

    private List<Commercial> allCDS;

    private Integer userIdZone;

    @Component(id = "selectedCDS")
    private Select selectedCDSComponent;

    void setupRender() {

        allJobs = new ArrayList<JobsList>();

        People currentUser = securityService.getPeopleFromUserID();
        //On va chercher la zone au niveau des commerciaux
        List<Commercial> commerciaux = commercialDao.findByProperty("uidCommercial", currentUser.getUid());
        Commercial comUser = null;
        if (!commerciaux.isEmpty()) {
            //En principe il n'y en a qu'un seul
            comUser = commerciaux.get(0);
        }

        JobsList userJob = null;
        if (comUser != null) {
            userIdZone = comUser.getZone();
            userJob = JobsList.getJobByIdRole(comUser.getCommercialRole());
        }

        if (userJob != null && userIdZone == null) {
            //Si zone non trouvée, on va regarder dans CrmUtilisateur
            List<CrmUtilisateur> crmUsers = crmDao.findByProperty("uidUtilisateur", currentUser.getUid());
            CrmUtilisateur crmUser = null;
            if (!crmUsers.isEmpty()) {
                //En principe il n'y en a qu'un seul
                crmUser = crmUsers.get(0);
            }
            userIdZone = null;
            if (crmUser != null) {
                userIdZone = crmUser.getIdZone();
            }
        }

        if (declaration != null) {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            logger.debug("declaration Id  wanted: " + declaration.getId());
            logger.debug("declaration date: " + declaration.getDonnees());
            declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
            String job = declarationDataBean.getJob();
            if (job != null && !job.isEmpty()) {
                selectedJob = JobsList.getJobByName(job);
            }
            zones = zoneDao.findAll();
            String idCDS = declarationDataBean.getIdCDS();
            if (idCDS != null && !idCDS.isEmpty()) {
                selectedCDS = commercialDao.findById(Integer.parseInt(idCDS));
            }
            allCDS = commercialDao.findAllCDS();
        } else {
            declarationDataBean = new DeclarationDataBean();

            if (userIdZone != null) {
                selectedZone = zoneDao.findById(userIdZone);
                declarationDataBean.setZone(selectedZone.getIdZone().toString());
            }

            if (userJob == null) {
                Name name = peopleDao.buildFullDn(currentUser.getUid());
                Utils utils = new Utils();
                List<Jobs> jobsForUser = utils.getJobsForUser(ldapTemplate, name.toString());
                if (!jobsForUser.isEmpty()) {
                    for (Jobs job : jobsForUser) {
                        userJob = JobsList.getJobByName(job.getCn());
                        if (userJob != null) {
                            break;
                        }
                    }
                }
            }

            if (userJob != null) {
                List<JobsList> subJobs = userJob.getSubJobs();
                allJobs.addAll(subJobs);
            }

            List<Zone> zones = zoneDao.findAll();
            this.zones = new ArrayList<Zone>();
            if (selectedZone != null) {
                Organisation userOrga = organisationDao.findById(selectedZone.getOrgznisationId());
                for (Zone zone : zones) {
                    Organisation zoneOrga = organisationDao.findById(zone.getOrgznisationId());
                    if (zoneOrga.getNomOrganisation().equals(userOrga.getNomOrganisation())) {
                        this.zones.add(zone);
                    }
                }
                allCDS = commercialDao.findCDSForZone(userIdZone);
                for (Commercial currentCommercial : allCDS) {
                    if (currentCommercial.getUidCommercial().equals(currentUser.getUid())) {
                        //Initialisation de la liste avec l'utilisateur courant dans le cas d'un CDS
                        selectedCDS = currentCommercial;
                        break;
                    }
                }
                if (allCDS.isEmpty()) {
                    allCDS = commercialDao.findAllCDS();
                }
            } else {
                this.zones.addAll(zones);
                allCDS = commercialDao.findAllCDS();
            }
        }

        if (allJobs.isEmpty()) {
            // On est dans un cas ou le job de l'utilisateur connecté n'est pas repertorié
            // On met tous les jobs dans la liste
            JobsList[] values = JobsList.values();
            for (JobsList currentJob : values) {
                allJobs.add(currentJob);
            }
        }
    }

    public SelectModel getZoneModel() {
        return (new ZoneModel(zones));
    }

    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }

    public DeclarationDataBean getDeclarationDataBean() {
        return declarationDataBean;
    }

    public boolean validateFields() {
        return false;
    }

    public Zone getZone() {
        return zoneDao.findById(Integer.valueOf(declarationDataBean.getZone()));
    }

    public JobsList getJob() {
        return selectedJob;
    }

    public void setDeclaration(Declaration declaration) {
        this.declaration = declaration;
    }

    public boolean isZoneEditable() {
        if (!editFlag) {
            return false;
        }

        People currentUser = securityService.getPeopleFromUserID();
        Name name = peopleDao.buildFullDn(currentUser.getUid());
        Utils utils = new Utils();
        List<Jobs> jobsForUser = utils.getJobsForUser(ldapTemplate, name.toString());
        JobsList userJob = null;
        if (!jobsForUser.isEmpty()) {
            for (Jobs job : jobsForUser) {
                userJob = JobsList.getJobByName(job.getCn());
                if (userJob != null) {
                    break;
                }
            }
        }

        // Si la déclaration est non nulle, on est en validation/edition.
        // Les informations sont éditables quelles qu'elles soient
        return selectedZone == null || declaration != null || (userJob != null && (userJob.equals(JobsList.DIRCOM_HOME)
                || userJob.equals(JobsList.DIRCOM_OFFICE) || userJob.equals(JobsList.DA)));
    }

    public Zone getSelectedZone() {
        return selectedZone;
    }

    public void setSelectedZone(Zone selectedZone) {
        this.selectedZone = selectedZone;
        declarationDataBean.setZone(selectedZone.getIdZone().toString());
    }

    public SelectModel getJobsModel() {
        return (new JobsModel(allJobs));
    }

    public JobsEncoder getJobsEncoder() {
        return new JobsEncoder();
    }

    public void setSelectedJob(JobsList selectedJob) {
        this.selectedJob = selectedJob;
        declarationDataBean.setJob(selectedJob.getLabel());
    }

    public JobsList getSelectedJob() {
        return selectedJob;
    }

    public boolean isHome() {

        boolean home = true;

        if (userIdZone != null) {
            Zone userZone = zoneDao.findById(userIdZone);
            Organisation userOrga = organisationDao.findById(userZone.getOrgznisationId());
            home = (userOrga.getNomOrganisation().equals("Home"));
        }

        return home;
    }

    public SelectModel getCommercialModel() {
        return (new CommercialModel(allCDS, crmDao));
    }

    public CommercialEncoder getCommercialEncoder() {
        return new CommercialEncoder(commercialDao);
    }

    public Commercial getSelectedCDS() {
        return selectedCDS;
    }

    public void setSelectedCDS(Commercial selectedCDS) {
        this.selectedCDS = selectedCDS;
        if (selectedCDS != null) {
            if (isHome() && selectedJob != null && selectedJob.equals(JobsList.TPE)) {
                declarationDataBean.setIdCDS(Integer.toString(selectedCDS.getIdCommercial()));
            }
        }
    }

    public void validateForm(Form form) {
        if (selectedJob != null) {
            if (selectedJob != null && selectedJob.equals(JobsList.TPE)) {
                if (selectedCDS == null) {
                    form.recordError(selectedCDSComponent, "CDS obligatoire pour Commercial TPE.");
                }
            }
        }
    }
}

