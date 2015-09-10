package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 02/09/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.JobsDao;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.ZoneDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.CrmUtilisateur;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.JobsList;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.JobsEncoder;
import com.linkeo.si.gestusr.utils.tapestry.JobsModel;
import com.linkeo.si.gestusr.utils.tapestry.ZoneEncoder;
import com.linkeo.si.gestusr.utils.tapestry.ZoneModel;
import org.apache.log4j.Logger;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.springframework.ldap.core.LdapTemplate;

import javax.naming.Name;
import java.util.ArrayList;
import java.util.List;

public class FormDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    private List<Zone> zones;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private OrganisationDao organisationDao;

    private Zone selectedZone;

    @Persist
    private DeclarationDataBean declarationDataBean;

    private Declaration declaration;

    @Inject
    private PeopleDao peopleDao;

    @Inject
    private JobsDao jobsDao;

    @Inject
    private CrmUtilisateurDao crmDao;

    @Inject
    private SecurityService securityService;

    @Inject
    private LdapTemplate ldapTemplate;

    @Property
    @SessionState
    private boolean editFlag;

    private Jobs selectedJob;

    private List<Jobs> allJobs;

//    @Component(id = "firstNameFild")
//    private TextField firstNameFild;


    void setupRender() {
        allJobs = new ArrayList<Jobs>();
        if (declaration != null) {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            logger.debug("declaration Id  wanted: " + declaration.getId());
            logger.debug("declaration date: " + declaration.getDonnees());
            declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
            selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
            String job = declarationDataBean.getJob();
            if (job != null && !job.isEmpty()) {
                selectedJob = jobsDao.findByPrimaryKey(job);
            }
            zones = zoneDao.findAll();
        } else {
            declarationDataBean = new DeclarationDataBean();

            // People currentUser =  peopleDao.findByPrimaryKey("flupinacci2");
            People currentUser = securityService.getPeopleFromUserID();
            List<CrmUtilisateur> crmUsers = crmDao.findByProperty("uidUtilisateur", currentUser.getUid());
            CrmUtilisateur crmUser = null;
            if (!crmUsers.isEmpty()) {
                crmUser = crmUsers.get(0);
            }
            Integer userIdZone = null;
            if (crmUser != null) {
                userIdZone = crmUser.getIdZone();
            }
            if (userIdZone != null) {
                selectedZone = zoneDao.findById(userIdZone);
                declarationDataBean.setZone(selectedZone.getIdZone().toString());
            }

            Name name = peopleDao.buildFullDn(currentUser.getUid());
            Utils utils = new Utils();
            List<Jobs> jobsForUser = utils.getJobsForUser(ldapTemplate, name.toString());
            if (!jobsForUser.isEmpty()) {
                for (Jobs job : jobsForUser) {
                    JobsList userJob = JobsList.getJobByName(job.getCn());
                    if (userJob != null) {
                        List<JobsList> subJobs = userJob.getSubJobs();
                        for (JobsList currentJob : subJobs) {
                            allJobs.add(jobsDao.findByPrimaryKey(currentJob.getJob()));
                        }
                    }
                }
            }
            List<Zone> zones = zoneDao.findAll();
            this.zones = new ArrayList<Zone>();
            if (userIdZone != null) {
                Organisation userOrga = organisationDao.findById(userIdZone);
                for (Zone zone : zones) {
                    Organisation zoneOrga = organisationDao.findById(zone.getOrgznisationId());
                    if (zoneOrga.getNomOrganisation().equals(userOrga.getNomOrganisation())) {
                        this.zones.add(zone);
                    }
                }
            } else {
                this.zones.addAll(zones);
            }
        }


        if (allJobs.isEmpty()) {
            // On est dans un cas ou le job de l'utilisateur connecté n'est pas repertorié
            // On met tous les jobs dans la liste
            JobsList[] values = JobsList.values();
            for (JobsList currentJob : values) {
                allJobs.add(jobsDao.findByPrimaryKey(currentJob.getJob()));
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

    public Jobs getJob() {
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
                break;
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
        return new JobsEncoder(jobsDao);
    }

    public void setSelectedJob(Jobs selectedJob) {
        this.selectedJob = selectedJob;
        declarationDataBean.setJob(selectedJob.getCn());
    }

    public Jobs getSelectedJob() {
        return selectedJob;
    }
}

