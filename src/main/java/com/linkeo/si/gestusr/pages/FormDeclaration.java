package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 02/09/2015.
 * Edited by Gino on 16/06/2023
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
import com.linkeo.si.gestusr.hibernate.gestusrEntities.UserGroup;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.UserGroupService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.DeclarationDataBean;
import com.linkeo.si.gestusr.utils.GestusrConstants;
import com.linkeo.si.gestusr.utils.Utils;
import com.linkeo.si.gestusr.utils.tapestry.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ListUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.log4j.Logger;
import org.apache.tapestry5.FieldValidator;
import org.apache.tapestry5.SelectModel;
import org.apache.tapestry5.ValueEncoder;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Persist;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.DateField;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Select;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.FieldValidatorSource;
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

    @Inject
    private UserGroupService userGroupService;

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

    private UserGroup selectedUserGroup;

    private List<UserGroup> allUserGroup;

    private Commercial selectedCDS;

    private Commercial selectedCDZ;

    private CrmUtilisateur selectedCDZCrm;

    private Commercial selectedRB;

    private CrmUtilisateur selectedRBCrm;

    private List<Commercial> allCDS;

    private List<Commercial> allCDZ;

    private Integer userIdZone;
    private Integer userIdBureau;

    @Component(id = "selectedBureau")
    private Select selectedBureauComponent;

    @Component(id = "selectedZone")
    private Select selectedZoneComponent;

    @Component(id = "zoneCDZ")
    private org.apache.tapestry5.corelib.components.Zone zoneCDZ;

    @Component(id = "zoneRB")
    private org.apache.tapestry5.corelib.components.Zone zoneRB;

    @Component(id = "zoneBureau")
    private org.apache.tapestry5.corelib.components.Zone zoneBureau;

    @Component(id = "zoneJob")
    private org.apache.tapestry5.corelib.components.Zone zoneJob;

    @Component(id = "zoneRegion")
    private org.apache.tapestry5.corelib.components.Zone zoneRegion;

    @Component(id = "zoneDepartement")
    private org.apache.tapestry5.corelib.components.Zone zoneDepartement;

    @Component(id = "zoneLabelBureau")
    private org.apache.tapestry5.corelib.components.Zone zoneLabelBureau;

    @Component(id = "zoneLabelDepartement")
    private org.apache.tapestry5.corelib.components.Zone zoneLabelDepartement;

    @Component(id = "zoneToRefresh")
    private org.apache.tapestry5.corelib.components.Zone zoneToRefresh;

    private People user;

    @Component(id = "dateOfarrivalParisTraining")
    private DateField dateOfarrivalParisTraining;

    @Component(id = "singleLaunch")
    private DateField singleLaunch;

    @Component(id = "weekOfRdv")
    private DateField weekOfRdv;

    @Inject
    Messages messages;

    @Inject
    private FieldValidatorSource fieldValidatorSource;

    private String validationType;

	public static final List<String> OBSOLETE_ZONES = Arrays.asList(Zones.LinkeoCommerceZone2.toString(), Zones.LinkeoCommerceZoneTT.toString(),
			Zones.IdepAgenceLyon.toString(), Zones.IdepAgenceParis1.toString(), Zones.IdepAgenceParis2.toString(),
            Zones.LinkeoCommercePME.toString(), Zones.StrategieCommunicationMB.toString(), Zones.LinkeoCommerceGC.toString());

    // point d'entree enregistrer declaration
    void setupRender() {
        if (!editFlagExists) {
            logger.debug("editFlag not set yet => setting value to " + updateFlag);
            editFlag = updateFlag;
        }
        setValidationType(Utils.NO_VALIDATION_REQUIRED);
        isDepart = departFlag;
        logger.debug("editFlag:" + editFlag + ", updateFlag:" + updateFlag);
        allJobs = new ArrayList<>(0);
        departements = new ArrayList<>(0);
        selectedDepartement = new ArrayList<>(0);
        allUserGroup = getUserGroup();
        this.zones = new ArrayList<>();

        if (!updateFlag) {
            /*
            * Si ajouter nouveau
            * */
            logger.debug("New declaration");
            People currentUser = securityService.getPeopleFromUserID();
            //On va chercher la zone au niveau des commerciaux
            /*
            * on va cherche les informations de l'utilisateur connecter et son information commercial
            * pour soutirrer les (zone et bureau) du nouveau utilisateur
            * */
            List<Commercial> commerciaux = commercialDao.findByProperty("uidCommercial", currentUser.getUid());
            Commercial comUser = null;
            if (!commerciaux.isEmpty()) {
                //En principe il n'y en a qu'un seul
                comUser = commerciaux.get(0);
            }

            /*
            * get job du nouveau utilisateur selon le role du commercial qui l'a ajouteé
            * */
            Job userJob = null;
            if (comUser != null) {
                userIdZone = comUser.getZone();
                userIdBureau = comUser.getBureau();
                /*
                * tsy azoko ;
                * role commercial 1 mety manana job service bdb anefa donc pourquoi Job ray no alaina ?
                * */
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
                logger.debug("donneesDeclaration" + donneesDeclaration);
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                declarationDataBean = gson.fromJson(donneesDeclaration, DeclarationDataBean.class);
                try {
                    Integer idZone = Integer.parseInt(declarationDataBean.getZone());
                    selectedZone = zoneDao.findById(idZone);
                } catch (Exception ignored) {
                }

                String[] codesDeps = StringUtils.split(declarationDataBean.getDepartement(), "/");
                if (codesDeps != null) {
                    for (String codesDep : codesDeps) {
                        String codeDepartement = StringUtils.trim(codesDep);
                        Departement departementFound = departementDao.findByCodeDepartement(codeDepartement);
                        if (departementFound != null && selectedZone != null && departementFound.getIdZone() == selectedZone.getIdZone()) {
                            selectedDepartement.add(departementFound);
                        }
                    }
                }

                String job = declarationDataBean.getJob();
                if (job != null && !job.isEmpty()) {
                    selectedJob = jobService.findByName(job);
                    if (selectedJob == null) {
                        selectedJob = jobService.findByName(Utils.UNDEFINED_WORK);
                    }
                    selectedUserGroup = userGroupService.findById(selectedJob.getIdUserGroupe());
                }
                List<Zone> zones = new ArrayList<>();
                if (selectedUserGroup != null) {
                    zones = zoneDao.findByOrganisationsIds(selectedUserGroup.getOrganisationIds());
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
                if (selectedZone != null) {
                    final List<Commercial> cdzForZone = commercialDao.findCDZForZone(selectedZone.getIdZone());
                    if (cdzForZone != null && !cdzForZone.isEmpty()) {
                        selectedCDZ = cdzForZone.get(0);
                        selectedCDZCrm = crmDao.findByProperty("uidUtilisateur", selectedCDZ.getUidCommercial()).get(0);
                    } else {
                        Commercial officeManager = commercialDao.findOfficeManagerForZone(selectedZone.getIdZone());
                        setSelectedRB(officeManager);
                    }
                    allCDZ = commercialDao.findAllCDZ();
                    findCDSandCDZforZone(selectedZone);
                }
            } else {
                declarationDataBean = new DeclarationDataBean();

                // Ajouter une valeur par défaut select
                if (CollectionUtils.isNotEmpty(allUserGroup) && allUserGroup.get(0) != null) {
                    allJobs = jobService.findJobByUserGroup(allUserGroup.get(0));
                    selectedUserGroup = allUserGroup.get(0);
                    List<Job> jobForUserGroup = jobService.findJobByUserGroup(allUserGroup.get(0));
                    if (CollectionUtils.isNotEmpty(jobForUserGroup) && jobForUserGroup.get(0) != null) {
                        selectedJob = jobForUserGroup.get(0);
                    }
                    setPays(allUserGroup.get(0).getPays());
                }

                if (userIdZone != null) {
                    selectedZone = zoneDao.findById(userIdZone);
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
                List<Zone> zones = new ArrayList<>();
                if (selectedUserGroup != null) {
                    zones = zoneDao.findByOrganisationsIds(selectedUserGroup.getOrganisationIds());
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
                //allJobs.addAll(jobService.findAllActiveJob());
                allJobs.addAll(jobService.findJobByUserGroup(selectedUserGroup));
            }

        } else {
            /*
            si update
            * */
            declarationDataBean = new DeclarationDataBean();
            if (user != null) {
                Declaration declaration = null;
                logger.debug("user_uid : "+user.getUid());
                declaration = declarationService.getDeclarationByUID(user.getUid());
                //declaration = declarationService.getDeclarationByUIDAndTreated(user.getUid()) != null ? declarationService.getDeclarationByUIDEnCoursAndTreated(user.getUid()) : declarationService.getDeclarationByUIDEnCours(user.getUid());
                if (declaration != null) {
                    logger.debug("declaration : " + declaration);
                    Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                    declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                    declarationDataBean.setId(declaration.getId());
                    selectedJob = jobService.findByName(declarationDataBean.getJob());
                    String[] codesDeps = StringUtils.split(declarationDataBean.getDepartement(), "/");
                    if (codesDeps != null) {
                        for (String codesDep : codesDeps) {
                            String codeDepartement = StringUtils.trim(codesDep);
                            Departement departement = departementDao.findByCodeDepartement(codeDepartement);
                            if (departement != null && departement.getIdZone() != null) {
                                selectedDepartement.add(departement);
                            }
                        }
                    }
                } else {
                    logger.info("Declaration with uid :" +user.getUid()+" not found");
                }

                String userUID = user.getUid();
                String lastName = user.getLastName();
                String firstName = user.getFirstName();
                String linkeoMail = user.getEmail();
                String linkeoLogin = StringUtils.remove(linkeoMail, "@linkeo.com");
                String linkeoTel = !StringUtils.equalsIgnoreCase(user.getTelephoneNumber(), "null") ? user.getTelephoneNumber() : "";
                String adress = user.getStreet();
                String city = user.getCity();
                String zip = user.getPostalCode();
                String intitule_zone = user.getEmployeetype();
                Name name = peopleDao.buildFullDn(userUID);

                CrmUtilisateur crmUser = crmDao.findByUidUtilisateur(user.getUid());
                String paysUser = null;
                if (crmUser != null) {
                    paysUser = crmUser.getPays();
                } else {
                    paysUser = declarationDataBean.getPays();
                }

                Commercial commercialUser = commercialDao.findByUidCommercial(userUID);
                if (commercialUser != null) {
                    if (commercialUser.getZone() != null) {
                        selectedZone = zoneDao.findById(commercialUser.getZone());
                    }
                    if (commercialUser.getBureau() != null) {
                        selectedBureau = bureauDao.findById(commercialUser.getBureau());
                    }
                    if (selectedBureau != null) {
                        declarationDataBean.setBureau(selectedBureau.getIdBureau().toString());
                    }
                    final List<Commercial> cdzForZone = commercialDao.findCDZForZone(commercialUser.getZone());
                    if (commercialUser.getZone() != null && cdzForZone != null && !cdzForZone.isEmpty()) {
                        setSelectedCDZ(cdzForZone.get(0));
                    } else {
                        Commercial officeManager = commercialDao.findOfficeManagerForZone(commercialUser.getZone());
                        setSelectedRB(officeManager);
                    }
                    Integer idCDS = commercialUser.getCds();
                    if (idCDS != null) {
                        selectedCDS = commercialDao.findById(idCDS);
                        declarationDataBean.setIdCDS(idCDS.toString());
                        selectedCDS = commercialDao.findById(commercialUser.getCds());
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

                if (selectedZone == null && StringUtils.isNotEmpty(intitule_zone)) {
                    selectedZone = zoneDao.findByIntituleZone(intitule_zone);
                }

                if (selectedZone != null) {
                    findCDSandCDZforZone(selectedZone);
                    declarationDataBean.setZone(selectedZone.getIdZone().toString());
                }

                declarationDataBean.setLastName(lastName);
                declarationDataBean.setFirstName(firstName);
                declarationDataBean.setLinkeoMail(linkeoMail);
                declarationDataBean.setTelLinkeo(linkeoTel);
                declarationDataBean.setAddress(adress);
                declarationDataBean.setCity(city);
                declarationDataBean.setZip(zip);
                declarationDataBean.setLogin(linkeoLogin);
                declarationDataBean.setUid(userUID);

                List<Jobs> jobsForUser = Utils.getJobsForUser(ldapTemplate, name.toString());
                selectedJob = jobService.findByLdapIds(jobsForUser, paysUser, selectedZone);

                if (selectedJob != null) {
                    selectedUserGroup = userGroupService.findById(selectedJob.getIdUserGroupe());
                    allJobs = jobService.findJobByUserGroup(selectedUserGroup);
                    this.zones = zoneDao.findByOrganisationsIds(selectedUserGroup.getOrganisationIds());
                    declarationDataBean.setOldJob(selectedJob.getJobName());
                    declarationDataBean.setPays(userGroupService.findById(selectedJob.getIdUserGroupe()).getPays());
                    declarationDataBean.setJob(selectedJob.getJobName());
                } else {
                    selectedJob = jobService.findByName(Utils.UNDEFINED_WORK);
                    allJobs = ListUtils.EMPTY_LIST;
                    this.zones = ListUtils.EMPTY_LIST;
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
        if (departements == null) {
            departements = new ArrayList<>();
        }
        return (new DepartementModel(new ArrayList<>(departements)));
    }

    /*
    * utiliser dans on success de DepartDeclation.java
    * */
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
        }
        ajaxResponseRenderer.addRender("zoneCDZ", zoneCDZ)
                .addRender("zoneBureau", zoneBureau).addRender("zoneLabelBureau", zoneLabelBureau)
                .addRender("zoneDepartement", zoneDepartement).addRender("zoneLabelDepartement", zoneLabelDepartement)
                .addRender("zoneRB", zoneRB);
    }

    private void findCDSandCDZforZone(Zone selectedZone) {
        if(selectedZone != null) {
            this.selectedZone = selectedZone;
            allCDS = commercialDao.findCDSForZone(selectedZone.getIdZone());
            bureaux = bureauDao.findByProperty("zone", selectedZone.getIdZone());
            if (CollectionUtils.isNotEmpty(bureaux)) {
                setValidationType(Utils.VALIDATION_REQUIRED);
            } else {
                setValidationType(Utils.NO_VALIDATION_REQUIRED);
            }
            List<CrmMappingDptZone> crmMappingDptZones = crmMappingDptZoneDao.findByProperty("zone", selectedZone.getIdZone());
            departements = departementDao.findByIds(crmMappingDptZones);
            final List<Commercial> cdzForZone = commercialDao.findCDZForZone(selectedZone.getIdZone());
            if(cdzForZone != null && !cdzForZone.isEmpty()) {
                setSelectedCDZ(cdzForZone.get(0));
            } else {
                setSelectedCDZ(null);
                Commercial officeManager = commercialDao.findOfficeManagerForZone(selectedZone.getIdZone());
                setSelectedRB(officeManager);
            }
        } else {
            this.selectedZone = null;
            setSelectedCDZ(null);
            allCDS = commercialDao.findAllCDS();
            bureaux = ListUtils.EMPTY_LIST;
            departements = ListUtils.EMPTY_LIST;
        }
    }

    public void onValueChangedFromSelectedUserGroup(UserGroup selectedUserGroup) {
        if (selectedUserGroup != null) {
            this.setSelectedUserGroup(selectedUserGroup);
            allJobs = jobService.findJobByUserGroup(selectedUserGroup);
            setPays(selectedUserGroup.getPays());
            this.zones = zoneDao.findByOrganisationsIds(selectedUserGroup.getOrganisationIds());
            List<Job> jobForUserGroup = jobService.findJobByUserGroup(selectedUserGroup);
            if (CollectionUtils.isNotEmpty(jobForUserGroup) && jobForUserGroup.get(0) != null) {
                selectedJob = jobForUserGroup.get(0);
            }
        } else {
            this.setSelectedUserGroup(null);
            allJobs = ListUtils.EMPTY_LIST;
            zones = ListUtils.EMPTY_LIST;
        }
        ajaxResponseRenderer
                .addRender("zoneJob", zoneJob)
                .addRender("zoneRegion", zoneRegion)
                .addRender("zoneToRefresh", zoneToRefresh);
    }

    public void onValueChangedFromSelectedJob(Job selectedJob){
        if(selectedJob != null){
            setSelectedJob(selectedJob);
            if(selectedJob.getIdRole() != null && (selectedJob.getIdRole() != 2 && selectedJob.getIdRole() != 3)) {
                if(declarationDataBean.getZone() != null)
                selectedZone = zoneDao.findById(Integer.parseInt(declarationDataBean.getZone()));
                findCDSandCDZforZone(this.selectedZone);
            }
            ajaxResponseRenderer.addRender("zoneToRefresh", zoneToRefresh);
        }
    }

    public FieldValidator getValidator() {
        if (StringUtils.isBlank(getValidationType())) {
            setValidationType(Utils.NO_VALIDATION_REQUIRED);
        }
        return fieldValidatorSource.createValidator(selectedBureauComponent, getValidationType(), null);
    }

    public FieldValidator getValidatorZone() {
        return fieldValidatorSource.createValidator(selectedZoneComponent, (isCommercial() ? Utils.VALIDATION_REQUIRED : Utils.NO_VALIDATION_REQUIRED), null);
    }

    public void setDonneesDeclaration(String donneesDeclaration) {
        this.donneesDeclaration = donneesDeclaration;
    }

    public boolean isZoneEditable() {
        if (!editFlag) {
            return false;
        }
        // Si la déclaration est non nulle, on est en validation/edition.
        // Les informations sont éditables quelles qu'elles soient
        //Les CDS et CDZ ne peuvent pas modifier la zone
        return selectedZone == null || donneesDeclaration != null ||
                (securityService.isUserInRole("ROLE_CAN_CREATE") || securityService.isUserInRole("ROLE_CAN_UPDATE") ||
                        securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT"));
    }

    public boolean isDReditable() {
        if (!editFlag) {
            return false;
        }
        return (securityService.isUserInRole("ROLE_CAN_CREATE") || securityService.isUserInRole("ROLE_CAN_UPDATE") ||
                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT"));
    }

    public boolean isRDeditable() {
        if (!editFlag) {
            return false;
        }
        return (securityService.isUserInRole("ROLE_CAN_CREATE") || securityService.isUserInRole("ROLE_CAN_UPDATE") ||
                securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT"));
    }

    public Zone getSelectedZone() {
        return selectedZone;
    }

    public void setSelectedZone(Zone selectedZone) {
        if (selectedZone != null) {
            this.selectedZone = selectedZone;
            declarationDataBean.setZone(selectedZone.getIdZone().toString());
        }
    }

    public void setPays(String pays) {
        declarationDataBean.setPays(pays);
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

    public SelectModel getUserGroupModel() {
        return (new UserGroupModel(allUserGroup));
    }

    public UserGroupEncoder getUserGroupEncoder() {
        return new UserGroupEncoder(userGroupService);
    }

    public void setSelectedJob(Job selectedJob) {
        this.selectedJob = selectedJob;
        declarationDataBean.setJob(selectedJob != null ? selectedJob.getJobName() : null);
    }

    public Job getSelectedJob() {
        return selectedJob;
    }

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
        StringBuffer stringBuffer = new StringBuffer();
        if (CollectionUtils.isNotEmpty(selectedDepartement)) {
            for (Departement departement : selectedDepartement) {
                if (departement != null && departement.getCodeDepartement() != null) {
                    stringBuffer.append(departement.getCodeDepartement());
                    stringBuffer.append("/");
                }
            }
            stringBuffer.setLength(stringBuffer.length() != 0 ? stringBuffer.length() - 1 : 0);
        }
        declarationDataBean.setDepartement(stringBuffer != null ? stringBuffer.toString() : null);

        if (selectedJob != null && selectedBureau == null && Utils.isAnyOf(selectedJob.getTypeResponsable(), GestusrConstants.COMMERCIAL, GestusrConstants.RESPONSABLE_BUREAU_ADJOINT, GestusrConstants.RESPONSABLE_BUREAU)) {
            if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                if (declarationDataBean.getDateOfarrivalParisTraining().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(dateOfarrivalParisTraining, messages.get("error_date_arrival_formation"));
                }
            }
            if (declarationDataBean.getSingleLaunch() != null) {
                if (declarationDataBean.getSingleLaunch().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(singleLaunch, messages.get("error_date_arrival_launch"));
                }
                if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                    if (declarationDataBean.getSingleLaunch().compareTo(declarationDataBean.getDateOfarrivalParisTraining()) < 0) {
                        form.recordError(singleLaunch, messages.get("error_date_training"));
                    }
                }
            }
            if (declarationDataBean.getWeekOfRdv() != null) {
                if (declarationDataBean.getWeekOfRdv().compareTo(declarationDataBean.getDateBeginLinkeo()) < 0) {
                    form.recordError(weekOfRdv, messages.get("error_date_arrival_rdv"));
                }
                if (declarationDataBean.getDateOfarrivalParisTraining() != null) {
                    if (declarationDataBean.getWeekOfRdv().compareTo(declarationDataBean.getDateOfarrivalParisTraining()) < 0) {
                        form.recordError(weekOfRdv, messages.get("error_date_training_rdv"));
                    }
                }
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

    public boolean isCommercial() {
        return selectedJob != null && selectedJob.isCommercialUser();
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

    public UserGroup getSelectedUserGroup() {
        return selectedUserGroup;
    }

    public void setSelectedUserGroup(UserGroup selectedUserGroup) {
        this.selectedUserGroup = selectedUserGroup;
    }

    public List<UserGroup> getUserGroup() {
        List<UserGroup> userGroups = new ArrayList<>();
        if (securityService.isUserInRole("ROLE_ADMIN") || securityService.isUserInRole("ROLE_SUPPORT")) {
            userGroups = userGroupService.findAllActiveUserGroup();
        } else {
            String uid = securityService.getUserID();
            List<CrmUtilisateur> crmUsers = crmDao.findByProperty("uidUtilisateur", uid);
            CrmUtilisateur crmUser = null;
            if (!crmUsers.isEmpty()) {
                //En principe il n'y en a qu'un seul
                crmUser = crmUsers.get(0);
            }
            if (crmUser != null && StringUtils.isNotEmpty(crmUser.getPays())) {
                userGroups = userGroupService.findByPays(crmUser.getPays());
            }
        }
        return userGroups;
    }

    public String getValidationType() {
        return validationType;
    }

    public void setValidationType(String validationType) {
        this.validationType = validationType;
    }

    public Commercial getSelectedRB() {
        return selectedRB;
    }

    public void setSelectedRB(Commercial selectedRB) {
        if (selectedRB == null || StringUtils.isBlank(selectedRB.getUidCommercial())) {
            this.selectedRB = selectedRB;
            setSelectedRBCrm(null);
        } else {
            this.selectedRB = selectedRB;
            CrmUtilisateur officeManager = crmDao.findByUidUtilisateur(selectedRB.getUidCommercial());
            if (officeManager != null) {
                setSelectedRBCrm(officeManager);
            }
        }
    }

    public CrmUtilisateur getSelectedRBCrm() {
        return selectedRBCrm;
    }

    public void setSelectedRBCrm(CrmUtilisateur selectedRBCrm) {
        this.selectedRBCrm = selectedRBCrm;
    }
}

