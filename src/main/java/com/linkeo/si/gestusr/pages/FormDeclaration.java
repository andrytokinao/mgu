package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 02/09/2015.
 */

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.Jobs;
import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.commons.directory.Zones;
import com.linkeo.si.gestusr.hibernate.apc.dao.*;
import com.linkeo.si.gestusr.hibernate.apc.entities.*;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.DateField;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.ajax.AjaxResponseRenderer;
import org.springframework.ldap.core.LdapTemplate;

import javax.naming.Name;
import java.util.*;

//TODO Code Specifique Commercial : formulaire à revoir pour gérer d'autres jobs (champs inutiles)
//Prévoir d'autres formulaires spécifiques, remonter les parties communes
public class FormDeclaration {
    private Logger logger = Logger.getLogger(getClass());

    private List<Zone> zones;

    private Zone selectedZone;


    private List<Bureau> bureaux;

    private Bureau selectedBureau;

    @Property
    private List<Departement> departements;

    @Property
    private List<Departement> selectedDepartement;

    @Persist
    private DeclarationDataBean declarationDataBean;

    @Persist
    private DeclarationDataBean oldDeclarationDataBean;

    private String donneesDeclaration;

    @Inject
    private ZoneDao zoneDao;

    @Inject
    private PaysDao paysDao;

    @Inject
    private BureauDao bureauDao;

    @Inject
    private OrganisationDao organisationDao;

    @Inject
    private DepartementDao departementDao;

    @Inject
    private CrmMappingDptZoneDao crmMappingDptZoneDao;

    @Inject
    private PeopleDao peopleDao;

    @Inject
    private CrmUtilisateurDao crmDao;

    @Inject
    private CommercialDao commercialDao;

    @Inject
    private SecurityService securityService;

    @Inject
    protected DeclarationService declarationService;

    @Inject
    private LdapTemplate ldapTemplate;

    @Inject
    private AjaxResponseRenderer ajaxResponseRenderer;

    @Inject
    private JobService jobService;

    @SessionState
    @Property
    private Boolean editFlag;
    private boolean editFlagExists;

    @Property
    private Boolean isDepart;
    private boolean departFlag;

    private boolean updateFlag = false;

    private boolean validateFlag = false;

    private boolean showFlag = false;

    private Job selectedJob;

    private List<Job> allJobs;

    private Commercial selectedCDS;

    private Commercial selectedCDZ;

    public CrmUtilisateur getSelectedCDSCrm() {
        return selectedCDSCrm;
    }

    public void setSelectedCDSCrm(CrmUtilisateur selectedCDSCrm) {
        this.selectedCDSCrm = selectedCDSCrm;
    }

    private CrmUtilisateur selectedCDSCrm;

    private CrmUtilisateur selectedCDZCrm;

    private List<Commercial> allCDS;

    private List<Commercial> allCDZ;

    private Integer userIdZone;
    private Integer userIdBureau;

//    @Component(id = "selectedCDS")
//    private Select selectedCDSComponent;

    @Component(id = "selectedBureau")
    private Select selectedBureauComponent;

    @Component(id = "selectedZone")
    private Select selectedZoneComponent;

    @Component(id = "zoneCDZ")
    private org.apache.tapestry5.corelib.components.Zone zoneCDZ;

    @Component(id = "zoneBureau")
    private org.apache.tapestry5.corelib.components.Zone zoneBureau;

    @Component(id = "zoneDepartement")
    private org.apache.tapestry5.corelib.components.Zone zoneDepartement;

    @Component(id = "zoneLabelBureau")
    private org.apache.tapestry5.corelib.components.Zone zoneLabelBureau;

    @Component(id = "zoneLabelDepartement")
    private org.apache.tapestry5.corelib.components.Zone zoneLabelDepartement;

//    @Component(id = "zoneCDS")
//    private org.apache.tapestry5.corelib.components.Zone zoneCDS;
//
//    @Component(id = "zoneLabelCDS")
//    private org.apache.tapestry5.corelib.components.Zone zoneLabelCDS;

    private People user;

    @Component(id = "dateOfarrivalParisTraining")
    private DateField dateOfarrivalParisTraining;

    @Component(id = "singleLaunch")
    private DateField singleLaunch;

    @Component(id = "weekOfRdv")
    private DateField weekOfRdv;

	public static final List<String> OBSOLETE_ZONES = Arrays.asList(Zones.LinkeoCommerceZone2.toString(), Zones.LinkeoCommerceZoneTT.toString(),
			Zones.IdepAgenceLyon.toString(), Zones.IdepAgenceParis1.toString(), Zones.IdepAgenceParis2.toString(),
            Zones.LinkeoCommercePME.toString(), Zones.StrategieCommunicationMB.toString(), Zones.LinkeoCommerceGC.toString());

    void setupRender() {
        if (!editFlagExists) {
            logger.debug("editFlag not set yet => setting value to " + updateFlag);
            editFlag = updateFlag;
        }
        isDepart =departFlag;
        logger.debug("editFlag:" + editFlag + ", updateFlag:" + updateFlag);
        allJobs = new ArrayList<>(0);
        departements = new ArrayList<>(0);
        selectedDepartement = new ArrayList<>(0);
        if (!updateFlag) {
            logger.debug("New declaration");
            People currentUser = securityService.getPeopleFromUserID();
            //On va chercher la zone au niveau des commerciaux
            List<Commercial> commerciaux = commercialDao.findByProperty("uidCommercial", currentUser.getUid());
            Commercial comUser = null;
            if (!commerciaux.isEmpty()) {
                //En principe il n'y en a qu'un seul
                comUser = commerciaux.get(0);
            }

            Job userJob = null;
            if (comUser != null) {
                userIdZone = comUser.getZone();
                userIdBureau = comUser.getBureau();
                userJob = jobService.findByRole((comUser.getCommercialRole()));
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

            if (donneesDeclaration != null) {
                logger.debug("Update declaration");
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                declarationDataBean = gson.fromJson(donneesDeclaration, DeclarationDataBean.class);
                selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
                String[] codesDeps = StringUtils.split(declarationDataBean.getDepartement(), "/");
                if (codesDeps != null) {
                    for (String codesDep : codesDeps) {
                        String codeDepartement = StringUtils.trim(codesDep);
                        selectedDepartement.add(departementDao.findByCodeDepartement(codeDepartement));
                    }
                }

                String job = declarationDataBean.getJob();
                if (job != null && !job.isEmpty()) {
                    selectedJob = jobService.findByName(job);
                }
                List<Zone> zones;
                Name name = peopleDao.buildFullDn(currentUser.getUid());
                boolean jobListContainsDirComFrance = false;
                List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                for (Jobs j : jobsForUser) {
                    if (j.getCn().equalsIgnoreCase(jobService.findByName("DIRCOM_FRANCE").getIntituleJobLdap())) {
                        jobListContainsDirComFrance = true;
                        break;
                    }
                }
                if (jobListContainsDirComFrance){
                    String query = zoneDao.queryForFindAll("id_zone > 0 and id_organisation=14");
                    zones = zoneDao.getHibernateTemplate().find(query);
                } else {
                    String query = zoneDao.queryForFindAll("id_zone > 0 and id_pays=1");
                    zones = zoneDao.getHibernateTemplate().find(query);
                }
                if (selectedZone != null && !zones.contains(selectedZone)) {
                    zones.add(selectedZone);
                }
                this.zones = new ArrayList<>();
                // Remove obsolete zones, except if it is current user's zone
                Iterator<Zone> it = zones.iterator();
                while (it.hasNext()) {
                    Zone z = it.next();
                    if (userIdZone != null && userIdZone.equals(z.getIdZone())) {
                        continue;
                    }
                    if (selectedZone != null && selectedZone.getIdZone().equals(z.getIdZone())) {
                        continue;
                    }
                    // remove obsolete zones and Home & Office ones
                    if (OBSOLETE_ZONES.contains(z.getIntituleZoneCommercial()) || (z.getOrgznisationId() != null && Arrays.asList(1, 2).contains(z.getOrgznisationId()))) {
                        it.remove();
                    }
                }
                if (selectedZone != null) {
                    Organisation userOrga = organisationDao.findById(selectedZone.getOrgznisationId());
                    for (Zone zone : zones) {
                        if (zone.getOrgznisationId().equals(userOrga.getIdOrganisation()) ||
                                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT")) {
                            this.zones.add(zone);
                        }
                    }
                    bureaux = bureauDao.findByProperty("zone", selectedZone.getIdZone());
                    if (departements == null) {
                        List<CrmMappingDptZone> crmMappingDptZones = crmMappingDptZoneDao.findByProperty("zone", selectedZone.getIdZone());
                        departements = departementDao.findByIds(crmMappingDptZones);
                    }
                } else {
                    this.zones.addAll(zones);
                    bureaux = new ArrayList<>(0);
                    departements = new ArrayList<>(0);
                }

                String idCDS = declarationDataBean.getIdCDS();
                if (idCDS != null && !idCDS.isEmpty()) {
                    selectedCDS = commercialDao.findById(Integer.parseInt(idCDS));
                }
                String idBureau = declarationDataBean.getBureau();
                if (idBureau != null && !idBureau.isEmpty()) {
                    selectedBureau = bureauDao.findById(Integer.parseInt(idBureau));
                }
                allCDS = commercialDao.findAllCDS();
                final List<Commercial> cdzForZone = commercialDao.findCDZForZone(selectedZone.getIdZone());
                if (selectedZone != null && cdzForZone != null && !cdzForZone.isEmpty()) {
                    selectedCDZ = cdzForZone.get(0);
                    selectedCDZCrm = crmDao.findByProperty("uidUtilisateur", selectedCDZ.getUidCommercial()).get(0);
                }
                allCDZ = commercialDao.findAllCDZ();
                findCDSandCDZforZone(selectedZone);
            } else {
                declarationDataBean = new DeclarationDataBean();
                if (userIdZone != null) {
                    selectedZone = zoneDao.findById(userIdZone);
                    Pays pays = paysDao.findById(selectedZone.getPays());
                    declarationDataBean.setZone(selectedZone.getIdZone().toString());
                    declarationDataBean.setPays(pays.getCodeAlpha2());
                }

                if (userIdBureau != null) {
                    selectedBureau = bureauDao.findById(userIdBureau);
                    declarationDataBean.setBureau(selectedBureau.getIdBureau().toString());
                }

                if (userJob == null) {
                    Name name = peopleDao.buildFullDn(currentUser.getUid());
                    List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                    if (!jobsForUser.isEmpty()) {
                        for (Jobs job : jobsForUser) {
                            userJob = jobService.findByLdapId(job.getCn());
                            if (userJob != null) {
                                break;
                            }
                        }
                    }
                } else {
                    List<Job> subJobs = jobService.getSubJob(userJob);
                    allJobs.addAll(subJobs);
                    if (userIdZone != null && userIdZone != 5 && userIdZone != 3003) {
                        //Pour la zone autre que Ile de France (version Home ou France), on enlève le job Commercial DOM TOM
                        allJobs.remove(jobService.findByName("DOMTOM"));
                        allJobs.remove(jobService.findByName("DOMTOM_FRANCE"));
                    }
                }

                Name name = peopleDao.buildFullDn(currentUser.getUid());
                List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                List<Zone> zones;
                boolean jobListContainsDirComFrance = false;
                for (Jobs j : jobsForUser) {
                    if (j.getCn().equalsIgnoreCase(jobService.findByName("DIRCOM_FRANCE").getIntituleJobLdap())) {
                        jobListContainsDirComFrance = true;
                        break;
                    }
                }
                if(jobListContainsDirComFrance){
                    String query = zoneDao.queryForFindAll("id_zone > 0 and id_organisation=14");
                    zones = zoneDao.getHibernateTemplate().find(query);
                } else {
                    String query = zoneDao.queryForFindAll("id_zone > 0 and id_pays=1");
                    zones = zoneDao.getHibernateTemplate().find(query);
                }
	            // Remove obsolete zones, except if it is current user's zone
	            Iterator<Zone> it = zones.iterator();
	            while (it.hasNext()) {
	            	Zone z = it.next();
		            if (userIdZone != null && userIdZone.equals(z.getIdZone())) {
			            continue;
		            }
		            if (selectedZone != null && selectedZone.getIdZone().equals(z.getIdZone())) {
		                continue;
                    }
		            // remove obsolete zones and Home & Office ones
		            if (OBSOLETE_ZONES.contains(z.getIntituleZoneCommercial()) || (z.getOrgznisationId() != null && Arrays.asList(1,2).contains(z.getOrgznisationId()))) {
		            	it.remove();
		            }
	            }

	            this.zones = new ArrayList<>();
                if (selectedZone != null) {
                    Organisation userOrga = organisationDao.findById(selectedZone.getOrgznisationId());
                    for (Zone zone : zones) {
                        if (zone.getOrgznisationId().equals(userOrga.getIdOrganisation()) ||
                                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT")) {
                            this.zones.add(zone);
                        }
                    }

                    allCDZ = getCDZForCurrentZone();
                    for (Commercial currentCommercial : allCDZ) {
                        if (currentCommercial.getUidCommercial().equals(currentUser.getUid())) {
                            //Initialisation de la liste avec l'utilisateur courant dans le cas d'un CDZ
                            setSelectedCDZ(currentCommercial);
                            break;
                        }
                    }
                    if (allCDZ.isEmpty()) {
                        allCDZ = commercialDao.findAllCDZ();
                    }

                    allCDS = commercialDao.findCDSForZone(userIdZone);
                    for (Commercial currentCommercial : allCDS) {
                        if (currentCommercial.getUidCommercial().equals(currentUser.getUid())) {
                            //Initialisation de la liste avec l'utilisateur courant dans le cas d'un CDS
                            final List<Commercial> cdzForZone = commercialDao.findCDZForZone(currentCommercial.getZone());
                            if(cdzForZone != null && !cdzForZone.isEmpty()) {
                                setSelectedCDZ(cdzForZone.get(0));
                            }
                            selectedCDS = currentCommercial;
                            selectedCDSCrm = crmDao.findByProperty("uidUtilisateur", selectedCDS.getUidCommercial()).get(0);
                            if (currentCommercial.getBureau() != null) {
                                selectedBureau = bureauDao.findById(currentCommercial.getBureau());
                            }
                            break;
                        }
                    }
                    if (allCDS.isEmpty()) {
                        allCDS = commercialDao.findAllCDS();
                    }
                } else {
                    this.zones.addAll(zones);
                    allCDS = commercialDao.findAllCDS();
                    allCDZ = commercialDao.findAllCDZ();
                }
            }

            if (allJobs.isEmpty()) {
                // On est dans un cas ou le job de l'utilisateur connecté n'est pas repertorié
                // On met tous les jobs dans la liste
                allJobs.addAll(jobService.findAllActiveJob());
            }
        } else {
            logger.debug("Update registred declaration");
            declarationDataBean = new DeclarationDataBean();
            if (user != null) {
                Declaration declaration = null;
                logger.debug("user_uid : "+user.getUid());
                declaration = declarationService.getDeclarationByUIDAndTreated(user.getUid()) != null ? declarationService.getDeclarationByUIDAndTreated(user.getUid()) : declarationService.getDeclarationByUID(user.getUid());
                if (declaration != null) {
                    logger.debug("declaration : " + declaration.toString());
                    Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                    declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                    String[] codesDeps = StringUtils.split(declarationDataBean.getDepartement(), "/");
                    if (codesDeps != null) {
                        for (String codesDep : codesDeps) {
                            String codeDepartement = StringUtils.trim(codesDep);
                            selectedDepartement.add(departementDao.findByCodeDepartement(codeDepartement));
                        }
                    }
                }
                String userUID = user.getUid();
                String lastName = user.getLastName();
                String firstName = user.getFirstName();
                String linkeoMail = user.getEmail();
                String linkeoTel = user.getTelephoneNumber();
                String adress = null;
                String city = null;
                String zip = null;
                CrmUtilisateur crmUser = null;
                String linkeoLogin = null;

                List<CrmUtilisateur> crmUsers = crmDao.findByProperty("uidUtilisateur", user.getUid());
                ClientXmlRpcOptimail clientXmlRpcOptimail = new ClientXmlRpcOptimail();

                if (!crmUsers.isEmpty()) {
                    crmUser = crmUsers.get(0);
                }

                if (crmUser != null) {
                    if (lastName == null || lastName.isEmpty()) {
                        lastName = crmUser.getLastName();
                    }
                    if (firstName == null || firstName.isEmpty()) {
                        firstName = crmUser.getFirstName();
                    }
                    if (linkeoMail == null || linkeoMail.isEmpty()) {
                        linkeoMail = crmUser.getEmail();
                    }
                    if (linkeoTel == null || linkeoTel.isEmpty() || linkeoTel.equals("null")) {
                        linkeoTel = crmUser.getMobile();
                        if (linkeoTel == null || linkeoTel.isEmpty() || linkeoTel.equals("null")) {
                            linkeoTel = "";
                        }
                    }
                    adress = crmUser.getAdresse();
                    city = crmUser.getVille();
                    zip = crmUser.getCodePostal();
                    linkeoLogin = clientXmlRpcOptimail.getIdUserByEmail(linkeoMail, "login");
                }

                Commercial commercialUser = null;
                List<Commercial> commercials = commercialDao.findByProperty("uidCommercial", user.getUid());
                if (!commercials.isEmpty()) {
                    commercialUser = commercials.get(0);
                }
                if (commercialUser != null) {
                    selectedZone = zoneDao.findById(commercialUser.getZone());
                    findCDSandCDZforZone(selectedZone);
                    declarationDataBean.setZone(selectedZone.getIdZone().toString());
                    Pays pays = paysDao.findById(selectedZone.getPays());
                    declarationDataBean.setPays(pays.getCodeAlpha2());
                    if (commercialUser.getBureau() != null) {
                        selectedBureau = bureauDao.findById(commercialUser.getBureau());
                    }
                    if (selectedBureau != null) {
                        declarationDataBean.setBureau(selectedBureau.getIdBureau().toString());
                    }
                    Name name = peopleDao.buildFullDn(commercialUser.getUidCommercial());
                    List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                    List<Zone> zones;
                    boolean jobListContainsDirComFrance = false;
                    for (Jobs j : jobsForUser) {
                        if (j.getCn().equalsIgnoreCase(jobService.findByName("DIRCOM_FRANCE").getIntituleJobLdap())) {
                            jobListContainsDirComFrance = true;
                            break;
                        }
                    }
                    if (jobListContainsDirComFrance){
                        String query = zoneDao.queryForFindAll("id_zone > 0 and id_organisation=14");
                        zones = zoneDao.getHibernateTemplate().find(query);
                    } else {
                        String query = zoneDao.queryForFindAll("id_zone > 0 and id_pays=1");
                        zones = zoneDao.getHibernateTemplate().find(query);
                    }
                    this.zones = new ArrayList<>();
                    Organisation userOrga = organisationDao.findById(selectedZone.getOrgznisationId());
                    for (Zone zone : zones) {
                        if (zone.getOrgznisationId().equals(userOrga.getIdOrganisation()) ||
                            securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT")) {
                            this.zones.add(zone);
                        }
                    }
                    final List<Commercial> cdzForZone = commercialDao.findCDZForZone(commercialUser.getZone());
                    if(commercialUser.getZone() != null && cdzForZone != null && !cdzForZone.isEmpty())
                    setSelectedCDZ(cdzForZone.get(0));
                    Integer idCDS = commercialUser.getCds();
                    if (idCDS != null) {
                        selectedCDS = commercialDao.findById(idCDS);
                        declarationDataBean.setIdCDS(idCDS.toString());
                        selectedCDS = commercialDao.findById(commercialUser.getCds());
                        selectedCDSCrm = crmDao.findByProperty("uidUtilisateur", selectedCDS.getUidCommercial()).get(0);
                    }
                    allCDZ = commercialDao.findAllCDZ();
                    allCDS = commercialDao.findAllCDS();
                    Commercial toRemoveCDS = null;
                    for (Commercial commercial : allCDS) {
                        if (commercial.getUidCommercial().equals(commercialUser.getUidCommercial())) {
                            toRemoveCDS = commercial;
                            break;
                        }
                    }
                    //Si la personne recherchée est un CDS, on l'enlève de la liste
                    if (toRemoveCDS != null) {
                        allCDS.remove(toRemoveCDS);
                    }

                    Commercial toRemoveCDZ = null;
                    for (Commercial commercial : allCDZ) {
                        if (commercial.getUidCommercial().equals(commercialUser.getUidCommercial())) {
                            toRemoveCDZ = commercial;
                            break;
                        }
                    }
                    //Si la personne recherchée est un CDZ, on l'enlève de la liste
                    if (toRemoveCDZ != null) {
                        allCDZ.remove(toRemoveCDZ);
                    }
                }
                declarationDataBean.setId(declaration.getId());
                declarationDataBean.setLastName(lastName);
                declarationDataBean.setFirstName(firstName);
                declarationDataBean.setLinkeoMail(linkeoMail);
                declarationDataBean.setTelLinkeo(linkeoTel);
                declarationDataBean.setAddress(adress);
                declarationDataBean.setCity(city);
                declarationDataBean.setZip(zip);
                declarationDataBean.setLogin(linkeoLogin);
                declarationDataBean.setUid(userUID);

                Name name = peopleDao.buildFullDn(userUID);
                List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                if (!jobsForUser.isEmpty()) {
                    for (Jobs job : jobsForUser) {
                        Job current = jobService.findByLdapId(job.getCn());
                        if (current != null) {
                            selectedJob = current;
                            break;
                        }
                    }
                }

                allJobs = jobService.findAllActiveJob();
                if (selectedJob != null) {
                    declarationDataBean.setJob(selectedJob.getJobName());
                    declarationDataBean.setOldJob(selectedJob.getJobName());
                }
                if (userIdZone != null && userIdZone != 5 && userIdZone != 3003) {
                    //Pour la zone autre que Ile de France (version Home ou France), on enlève le job Commercial DOM TOM
                    allJobs.remove(jobService.findByName("DOMTOM"));
                    allJobs.remove(jobService.findByName("DOMTOM_FRANCE"));
                }
            }
            oldDeclarationDataBean = (DeclarationDataBean) declarationDataBean.clone();
        }
    }

    public SelectModel getZoneModel() {
        return (new ZoneModel(zones));
    }

    public ZoneEncoder getZoneEncoder() {
        return new ZoneEncoder(zoneDao);
    }

    public SelectModel getBureauModel() {
        return (new BureauModel(bureaux));
    }

    public BureauEncoder getBureauEncoder() {
        return new BureauEncoder(bureauDao);
    }

    public ValueEncoder<Departement>  getDepartementEncoder() {
        return new DepartementEncoder(departementDao);
    }

    public SelectModel getDepartementModel() {
        if (departements==null){
            departements = new ArrayList<>();
        }
        return (new DepartementModel(new ArrayList<>(departements)));
    }

    public DeclarationDataBean getDeclarationDataBean() {
        return declarationDataBean;
    }

    public DeclarationDataBean getOldDeclarationDataBean() {
        return oldDeclarationDataBean;
    }

    public boolean validateFields() {
        return false;
    }

    public Zone getZone() {
        try {
            return zoneDao.findById(Integer.valueOf(declarationDataBean.getZone()));
        } catch (Exception e) {
            return null;
        }
    }

    public Bureau getBureau() {
        try {
            return bureauDao.findById(Integer.valueOf(declarationDataBean.getBureau()));
        } catch (Exception e) {
            return null;
        }
    }

    public Job getJob() {
        return selectedJob;
    }

    public CrmUtilisateur getSelectedCDZCrm() {
        return selectedCDZCrm;
    }

    public void setSelectedCDZCrm(CrmUtilisateur selectedCDZCrm) {
        this.selectedCDZCrm = selectedCDZCrm;
    }

    public void onValueChangedFromSelectedZone(Zone selectedZone){
        if(selectedZone != null){
            setSelectedZone(selectedZone);
            findCDSandCDZforZone(selectedZone);
            String selectedJobId = declarationDataBean.getJob();
            if (allCDS != null && !allCDS.isEmpty() &&
                    (selectedJobId == null || Arrays.asList(Utils.isAnyOf(selectedJobId, "RD", "DR", "RB_FRANCE", "RB_ADJOINT_FRANCE", "DR_FRANCE")).contains(selectedJobId))) {
                selectedCDSCrm = crmDao.findByProperty("uidUtilisateur", allCDS.get(0).getUidCommercial()).get(0);
            }
        }
            ajaxResponseRenderer.addRender("zoneCDZ", zoneCDZ)
                    .addRender("zoneBureau", zoneBureau).addRender("zoneLabelBureau", zoneLabelBureau)
                    .addRender("zoneDepartement", zoneDepartement).addRender("zoneLabelDepartement", zoneLabelDepartement);
//                    .addRender("zoneCDS", zoneCDS).addRender("zoneLabelCDS", zoneLabelCDS);
    }

    private void findCDSandCDZforZone(Zone selectedZone) {
        if(selectedZone != null) {
            this.selectedZone = selectedZone;
            allCDS = commercialDao.findCDSForZone(selectedZone.getIdZone());
            bureaux = bureauDao.findByProperty("zone", selectedZone.getIdZone());
            List<CrmMappingDptZone> crmMappingDptZones = crmMappingDptZoneDao.findByProperty("zone", selectedZone.getIdZone());
            departements = departementDao.findByIds(crmMappingDptZones);
            final List<Commercial> cdzForZone = commercialDao.findCDZForZone(selectedZone.getIdZone());
            if(cdzForZone != null && !cdzForZone.isEmpty()) {
                setSelectedCDZ(cdzForZone.get(0));
            } else {
                setSelectedCDZ(null);
            }
        } else {
            this.selectedZone = null;
            setSelectedCDZ(null);
            allCDS = commercialDao.findAllCDS();
            bureaux = ListUtils.EMPTY_LIST;
            departements = ListUtils.EMPTY_LIST;
        }
    }

    public void onValueChangedFromSelectedJob(Job selectedJob){
        if(selectedJob != null){
            setSelectedJob(selectedJob);
            if(selectedJob.getIdRole() != null && (selectedJob.getIdRole() != 2 && selectedJob.getIdRole() != 3)) {
                if(declarationDataBean.getZone() != null)
                selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
                findCDSandCDZforZone(this.selectedZone);
                selectedCDSCrm = new CrmUtilisateur();
            }
        }

        ajaxResponseRenderer.addRender("zoneBureau", zoneBureau).addRender("zoneLabelBureau", zoneLabelBureau)
            .addRender("zoneDepartement", zoneDepartement).addRender("zoneLabelDepartement", zoneLabelDepartement);
       //     .addRender("zoneCDS", zoneCDS).addRender("zoneLabelCDS", zoneLabelCDS);
    }



    public void setDonneesDeclaration(String donneesDeclaration) {
        this.donneesDeclaration = donneesDeclaration;
    }

    public boolean isZoneEditable() {
        if (!editFlag) {
            return false;
        }
        Job userJob = getJobForCurrentUser();
        // Si la déclaration est non nulle, on est en validation/edition.
        // Les informations sont éditables quelles qu'elles soient
        //Les CDS et CDZ ne peuvent pas modifier la zone
        return selectedZone == null || donneesDeclaration != null ||
                (userJob != null && Utils.isAnyOf(userJob.getJobName(), "DIRCOM_HOME","DIRCOM_FRANCE","DIRCOM_OFFICE","DA","DR_FRANCE")) ||
                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT");
    }

    private Job getJobForCurrentUser() {
        People currentUser = securityService.getPeopleFromUserID();
        Name name = peopleDao.buildFullDn(currentUser.getUid());
        List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
        Job userJob = null;
        if (!jobsForUser.isEmpty()) {
            for (Jobs job : jobsForUser) {
                userJob = jobService.findByLdapId(job.getCn());
                if (userJob != null) {
                    break;
                }
            }
        }
        return userJob;
    }

    public boolean isDReditable(){
        if (!editFlag) {
            return false;
        }
        Job userJob = getJobForCurrentUser();
        return (userJob != null && Utils.isAnyOf(userJob.getJobName(), "DIRCOM_HOME","DIRCOM_FRANCE")) ||
                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT");
    }

    public boolean isRDeditable(){
        if (!editFlag) {
            return false;
        }
        Job userJob = getJobForCurrentUser();
        return (userJob != null && Utils.isAnyOf(userJob.getJobName(), "RD", "DR", "RB_FRANCE", "RB_ADJOINT_FRANCE", "DR_FRANCE")) ||
                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT");
    }

    public Zone getSelectedZone() {
        return selectedZone;
    }

    public void setSelectedZone(Zone selectedZone) {
        this.selectedZone = selectedZone;
        declarationDataBean.setZone(selectedZone.getIdZone().toString());
    }

    public Bureau getSelectedBureau() {
        return selectedBureau;
    }

    public void setSelectedBureau(Bureau selectedBureau) {
        this.selectedBureau = selectedBureau;
        declarationDataBean.setBureau(selectedBureau != null ? selectedBureau.getIdBureau().toString() : null);
    }

    public SelectModel getJobsModel() {
        return (new JobsModel(allJobs));
    }

    public JobsEncoder getJobsEncoder() {
        return new JobsEncoder(jobService);
    }

    public void setSelectedJob(Job selectedJob) {
        this.selectedJob = selectedJob;
        declarationDataBean.setJob(selectedJob != null ? selectedJob.getJobName() : null);
    }

    public Job getSelectedJob() {
        return selectedJob;
    }

//    public boolean isFrance() {
//        boolean france;
//        if (updateFlag) {
//            //Dans le cas Update, on se base sur le Job de la personne qui va etre modifee
//            france = false;
//            if (selectedJob != null) {
//                france = selectedJob.isFrance();
//            }
//        } else {
//            //Dans le cas Create et Edit, on se base sur la zone de la personne connectee
//            france = true;
//            if (userIdZone != null && userIdZone > 0) {
//                Zone userZone = zoneDao.findById(userIdZone);
//                Organisation userOrga = organisationDao.findById(userZone.getOrgznisationId());
//                france = (userOrga.getNomOrganisation().equalsIgnoreCase("france"));
//            }
//        }
//        return france;
//    }
//
//    @Deprecated
//    public boolean isHome() {
//        boolean home;
//        //if (updateFlag) {
//            //Dans le cas Update, on se base sur le Job de la personne qui va etre modifee
//            home = false;
//            if (selectedJob != null) {
//                home = selectedJob.isHome();
//            }
//        /*} else {
//            //Dans le cas Create et Edit, on se base sur la zone de la personne connectee
//            home = true;
//            if (userIdZone != null && userIdZone > 0) {
//                Zone userZone = zoneDao.findById(userIdZone);
//                Organisation userOrga = organisationDao.findById(userZone.getOrgznisationId());
//                home = (userOrga.getNomOrganisation().equalsIgnoreCase("home"));
//            }
//        }*/
//        return home;
//    }

    public SelectModel getCommercialModel() {
        if(selectedCDZ != null){
            allCDS = commercialDao.findCDSForZone(selectedCDZ.getZone());
        }
        return (new CommercialModel(allCDS, crmDao, zoneDao));
    }

    public SelectModel getCDZModel() {
        return (new CommercialModel(allCDZ, crmDao, zoneDao));
    }

    public CommercialEncoder getCommercialEncoder() {
        return new CommercialEncoder(commercialDao);
    }

    public Commercial getSelectedCDS() {
        return selectedCDS;
    }

    public List<Commercial> getCDZForCurrentZone(){
        if(selectedZone != null){
            return commercialDao.findCDZForZone(selectedZone.getIdZone());
        }
        return commercialDao.findAllCDZ();
    }

    public CrmUtilisateur getCrmCDZForCurrentZone(){
        if(commercialDao.findCDZForZone(selectedZone.getIdZone()) != null && !commercialDao.findCDZForZone(selectedZone.getIdZone()).isEmpty())
        return crmDao.findByProperty("uid_utilisateur", commercialDao.findCDZForZone(selectedZone.getIdZone())).get(0);
        return null;
    }


//    public void setSelectedCDS(Commercial selectedCDS) {
//        this.selectedCDS = selectedCDS;
//        if (selectedCDS != null) {
//            if (isHome() && selectedJob != null && selectedJob.equals(JobsList.TPE)) {
//                declarationDataBean.setIdCDS(Integer.toString(selectedCDS.getIdCommercial()));
//            } else {
//                declarationDataBean.setIdCDS(null);
//            }
//        } else {
//            declarationDataBean.setIdCDS(null);
//        }
//    }

    public void setSelectedCDZ(Commercial selectedCDZ) {
        if(selectedCDZ != null) {
            this.selectedCDZ = selectedCDZ;
            selectedCDZCrm = crmDao.findByProperty("uidUtilisateur", this.selectedCDZ.getUidCommercial()).get(0);
        }else {
            this.selectedCDZ = null;
            selectedCDZCrm = null;
        }
    }

    public Commercial getSelectedCDZ() {
        return selectedCDZ;
    }

    public void validateForm(Form form) {
        if (selectedZone == null) {
            //Test uniquement pour la selectedZone car c'est le seul champ qui peut etre disabled et donc non setté a un moment donnée
            String zoneId = declarationDataBean.getZone();
            if (zoneId != null) {
                selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
            }
        }
//        if (selectedJob != null && selectedJob.isHome() && !selectedJob.equals(JobsList.TPE) && selectedCDS != null) {
//            form.recordError(selectedCDSComponent, "Seuls les commerciaux peuvent avoir un reponsable de bureau.");
//        }
        if (selectedJob != null && selectedBureau == null && Utils.isAnyOf(selectedJob.getJobName(), "COM_FRANCE", "DOMTOM_FRANCE", "RB_ADJOINT_FRANCE", "RB_FRANCE")) {

            if (CollectionUtils.isNotEmpty(selectedDepartement)) {
                StringBuffer stringBuffer = new StringBuffer();
                for (Departement departement : selectedDepartement) {
                    if (departement != null && departement.getCodeDepartement() != null) {
                        stringBuffer.append(departement.getCodeDepartement());
                        stringBuffer.append("/");
                    }
                }
                stringBuffer.setLength(stringBuffer.length() != 0 ? stringBuffer.length() - 1 : 0);
                declarationDataBean.setDepartement(stringBuffer.toString());
            }
//
//        if (selectedJob != null && selectedJob.isHome() && !selectedJob.equals(JobsList.TPE) && selectedCDS != null) {
//            form.recordError(selectedCDSComponent, "Seuls les commerciaux peuvent avoir un reponsable de bureau.");
//        }
//        if (selectedJob != null && selectedJob.isFrance() && selectedBureau == null && Arrays.asList(JobsList.COM_FRANCE, JobsList.DOMTOM_FRANCE, JobsList.RB_ADJOINT_FRANCE, JobsList.RB_FRANCE).contains(selectedJob)) {
//            form.recordError(selectedBureauComponent, "Les commerciaux, technicocommerciaux et responsables de bureau France doivent être associés à un bureau.");
//        }

//        if (selectedJob != null && selectedZone != null) {
//            Organisation zoneOrga = organisationDao.findById(selectedZone.getOrgznisationId());
//            if (zoneOrga.getNomOrganisation().equalsIgnoreCase("home") && !selectedJob.isHome()) {
//                form.recordError(selectedZoneComponent, "Une région 'Office' ne peut pas etre associee à un job 'Home'.");
//            } else if (zoneOrga.getNomOrganisation().equalsIgnoreCase("televente") && (!selectedJob.isHome() && !selectedJob.isFrance())) {
//	            form.recordError(selectedZoneComponent, "Une région 'Televente' ne peut pas etre associee à un job 'Office'.");
//            } else if (!zoneOrga.getNomOrganisation().equalsIgnoreCase("home") && selectedJob.isHome()) {
//                form.recordError(selectedZoneComponent, "Une région 'Home' ne peut pas etre associee à un job 'Office'.");
//            }
//
//            if (selectedJob.isHome() && selectedJob.equals(JobsList.TPE) && selectedCDS != null) {
//                if (!Objects.equals(selectedCDS.getZone(), selectedZone.getIdZone())) {
//                    form.recordError(selectedCDSComponent, "La région selectionnee doit correspondre a celle du RB.");
//                }
//            }
//            if (selectedBureau != null && selectedJob.isFrance() && Arrays.asList(JobsList.COM_FRANCE, JobsList.DOMTOM_FRANCE, JobsList.TECHNICOCOM_FRANCE, JobsList.RB_ADJOINT_FRANCE, JobsList.RB_FRANCE).contains(selectedJob)) {
//                if (!selectedBureau.getZone().equals(selectedZone.getIdZone())) {
//                    form.recordError(selectedCDSComponent, "La région selectionnee doit correspondre a celle du bureau.");
//                }
//            }
//        }
            if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                if (declarationDataBean.getDateOfarrivalParisTraining().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(dateOfarrivalParisTraining, "La date d'arrivee doit etre anterieure a la date de debut de formation.");
                }
            }
            if (declarationDataBean.getSingleLaunch() != null) {
                if (declarationDataBean.getSingleLaunch().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(singleLaunch, "La date d'arrivee doit etre anterieure a la date de lancement sur le terrain");
                }
                if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                    if (declarationDataBean.getSingleLaunch().compareTo(declarationDataBean.getDateOfarrivalParisTraining()) < 0) {
                        form.recordError(singleLaunch, "La date de debut de formation doit etre anterieure a la date de lancement sur le terrain.");
                    }
                }
            }
            if (declarationDataBean.getWeekOfRdv() != null) {
                if (declarationDataBean.getWeekOfRdv().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(weekOfRdv, "La date d'arrivee doit etre anterieure a la date de debut de prise de RDV.");
                }
                if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                    if (declarationDataBean.getWeekOfRdv().compareTo(declarationDataBean.getDateOfarrivalParisTraining()) < 0) {
                        form.recordError(weekOfRdv, "La date de debut de formation doit etre anterieure a la date de debut de prise de RDV.");
                    }
                }
/*            if (declarationDataBean.getSingleLaunch() != null) {
                if (declarationDataBean.getWeekOfRdv().compareTo(declarationDataBean.getSingleLaunch()) < 0) {
                    form.recordError(weekOfRdv, "La date de lancement sur le terrain doit etre anterieure a la date de debut de prise de RDV.");
                }
            }*/
            }
        }
    }

    public People getUser() {
        return user;
    }

    public void setUser(People user) {
        this.user = user;
    }

    public boolean isUpdateFlag() {
        return updateFlag;
    }

    public void setUpdateFlag(boolean updateFlag) {
        this.updateFlag = updateFlag;
    }

    public boolean isJobFound() {
        //Dans les autres cas que Update, on affiche les champs du job même si pas trouvé
        return !updateFlag || (updateFlag && selectedJob != null);
    }

    public boolean isZoneFound() {
        //Dans les autres cas que Update, on affiche les champs du job même si pas trouvé
        return !updateFlag || (updateFlag && selectedZone != null);
    }

    public boolean isSelectedCDSCRMFound(){
        return (selectedCDSCrm != null);
    }

    public boolean isCanDisplayTelLinkeo() {
        return validateFlag || updateFlag;
    }

    public void setValidateFlag(boolean validateFlag) {
        this.validateFlag = validateFlag;
    }

    public boolean isShowFlag() {
        return !editFlag || updateFlag;
    }

    public boolean isDepartFlag() {
        return departFlag;
    }

    public void setDepartFlag(boolean departFlag) {
        this.departFlag = departFlag;
    }
}

