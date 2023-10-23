package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.configuration.Config;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.utils.*;
import net.sf.json.JSONObject;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;
import org.springframework.scheduling.quartz.SchedulerAccessor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

import static com.linkeo.si.gestusr.utils.GestusrConstants.declarationDataBeanDateLeavingLinkeo;
import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.getDataBeanDateLeavingLinkeo;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js", "context:js/moment.min.js"})
public class EditDeclaration extends AbstractPage {

    private static final String saveSubmitTypeAction = "saveSubmitType";
    private static final String validateSubmitTypeAction = "validateSubmitType";
    private static final String exitSubmitTypeAction = "exitSubmitType";
    private static final String removeSubmitTypeAction = "removeSubmitType";
    private String action;

    @Persist(PersistenceConstants.FLASH)
    private Long idDeclaration;

    @Component(id = "saveSubmitType")
    private Submit saveSubmitType;

    @Component(id = "validateSubmitType")
    private Submit validateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

    @Component(id = "removeSubmitType")
    private Submit removeSubmitType;

    @Component(id = "updateDepartureDate")
    private Submit updateDepartureDate;

    @Component(id = "editDeclarationsform")
    private Form form;

    @Component
    private FormDeclaration formDeclaration;

    @SessionState
    private Boolean editFlag;
    private boolean editFlagExists;

    @Inject
    protected OrganisationDao organisationDao;

    @Inject
    protected CrmUtilisateurDao crmUtilisateurDao;

    @Inject
    protected CommercialDao commercialDao;

    @Property
    private Date dateDepartLinkeo;

    @Property
    private String uidResponsableOrRemplacant;

    @Component(id = "uidLinkeo")
    private TextField uidLinkeoField;

    @Persist
    @Property
    private String uidLinkeo;

    @Component(id = "loginLinkeo")
    private TextField loginLinkeoField;

    @Persist
    @Property
    private String loginLinkeo;

    @Persist
    @Property
    private boolean loginExists;

    @Persist
    @Property
    private boolean uidExists;

    @Persist
    @Property
    private String uidExistsInService;

    @Persist
    @Property
    private String emailWithLoginExistsInService;

    @Persist
    @Property
    private boolean hasError;

    @Property
    private boolean mailRedirection;

    @Inject
    Messages message;

    @Persist
    @Property
    private Date dateDepartLinkeoNew;

    private final static String LDAP_URLBASE = Config.getEnv("ldap.urlBase", "http://si-play1.linkeo.com:9000/people?uid=%s");
    private final static String JIRA_URL_PROFILE = Config.getEnv("jira.urlProfile", "http://jira.linkeo.com/secure/ViewProfile.jspa?name=%s");
    private final static String OPTIMAIL_URLBASE = Config.getEnv("ldap.urlBase", "http://optimail-lnk.linkeo.com/admin/_top?login=%s");
    private final static String CRM_URLBASE = Config.getEnv("crm.urlBase", "http://si.linkeo.com/crm/fr/supervision/");

    private final static String CRM_USER_PAGE = CRM_URLBASE + "cda/vieweditcrmutilisateur/%s";
    private final static String COMMERCIAL_USER_PAGE = CRM_URLBASE + "vieweditcommercial/%s";

    void setupRender() {
        if (!editFlagExists) {
            throw new IllegalStateException("Direct access to this page is not allowed. Please go to index page first.");
        }
        formDeclaration.setDepartFlag(isDepart());
        if (currentUser != null) {
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    void loadData() {
        logger.info("Initialisation de la page editDeclaration for declaration#" + idDeclaration);
        Declaration declaration = null;
        if (idDeclaration != null) {
            declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null) {
                formDeclaration.setDonneesDeclaration(declaration.getDonnees());
                if (declaration.getType().equalsIgnoreCase(TypeDeclaration.UPDATE.toString()) && !declaration.getState().equalsIgnoreCase(DeclarationState.TRAITEE.toString())) {
                    //Update ou départ
                    currentUser = Utils.ldapGetPeopleByUid(peopleDao, declaration.getUidUser());
                }
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                dateDepartLinkeo = declarationDataBean.getDateLeavingLinkeo();
                mailRedirection = declarationDataBean.getMailRedirection() != null ? declarationDataBean.getMailRedirection() : false;
                uidResponsableOrRemplacant = declarationDataBean.getUidResponsableOrRemplacant();
            } else {
                throw new IllegalArgumentException("No declaration found for ID " + idDeclaration + ". Unable to proceed !");
            }
            formDeclaration.setValidateFlag(true);
        } else {
            throw new IllegalArgumentException("No declaration ID was specified. Unable to proceed !");
        }
    }

    Long onPassivate() {
        return idDeclaration;
    }

    void onActivate(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
        loadData();
    }

    void onValidateFromEditDeclarationsform() {
        formDeclaration.validateForm(form);
        if (!form.getHasErrors() || StringUtils.equals(action, exitSubmitTypeAction)) {
            form.clearErrors();
        }
    }

    @CommitAfter
    String onSuccess() {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        String jsonDecDataBean = null;

        if (StringUtils.equals(action, saveSubmitTypeAction)) {
            if (declaration != null) {
                declarationDataBean.setLinkeoMail(null);
                declarationDataBean.setUid(null);
                declarationDataBean.setLogin(null);
                jsonDecDataBean = gson.toJson(declarationDataBean);
                declaration.setDonnees(jsonDecDataBean);
                declarationService.update(declaration);
                logger.info("update declaration#" + declaration.getId() + " : successfull");
            } else {
                logger.info("update declaration#" + idDeclaration + " : failed");
            }
        } else if (StringUtils.equals(action, validateSubmitTypeAction)) {
            if (declaration != null) {
                String login = StringUtils.isNotEmpty(loginLinkeo)
                        ? loginLinkeo
                        : (StringUtils.isNotEmpty(declarationDataBean.getLogin())
                        ?  declarationDataBean.getLogin()
                        : Utils.generateLogin(declarationDataBean.getFirstName(), declarationDataBean.getLastName()));
                String email = Utils.generateEmail(login);

                String uid = StringUtils.isNotEmpty(uidLinkeo)
                        ? uidLinkeo
                        : (StringUtils.isNotEmpty(declarationDataBean.getUid())
                        ?  declarationDataBean.getUid()
                        : Utils.generateUid(declarationDataBean.getFirstName(), declarationDataBean.getLastName()));

                // save data
                declarationDataBean.setLinkeoMail(email);
                declarationDataBean.setLogin(login);
                declarationDataBean.setUid(uid);
                jsonDecDataBean = gson.toJson(declarationDataBean);
                declaration.setDonnees(jsonDecDataBean);
                declarationService.update(declaration);

                logger.info("declaration#" + declaration.getId() + " saved before checking and validation");

                // check les identites
                emailWithLoginExistsInService = Utils.emailWithLoginExistsInService(declarationDataBean.getLogin(), declarationService);
                loginExists = StringUtils.isNotEmpty(emailWithLoginExistsInService);
                uidExistsInService = Utils.uidExistsInService(declarationDataBean.getUid(), declarationService,
                        peopleDao, crmUtilisateurDao, commercialDao);
                uidExists = StringUtils.isNotEmpty(uidExistsInService);

                // faire des propositions
                if (loginExists) {
                    // générer un login/email inexistant
                    loginLinkeo = Utils.generateValidLogin(declarationService, declarationDataBean.getFirstName(), declarationDataBean.getLastName());
                }

                if (uidExists) {
                    // générer un uid inexistant partout !!!!!! ca prend du temps
                    uidLinkeo = Utils.generateUIDLinkeo(declarationService, peopleDao, crmUtilisateurDao, commercialDao,
                            declarationDataBean.getFirstName(), declarationDataBean.getLastName());
                }

                hasError = loginExists || uidExists;

                if (!hasError) {
                    // validation is OK
                    declaration.setUidUser(declarationDataBean.getUid());
                    declaration.setState(DeclarationState.VALIDEE.toString());
                    declarationService.update(declaration);
                    logger.info("declaration#" + declaration.getId() + " passed to " + DeclarationState.VALIDEE);
                    logger.info("action : update of table declaration#" + declaration.getId() + "------> Success");

                    Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
                    Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
                    for (Class<? extends AbstractAction> c : allClasses) {
                        Class[] theInterfaces = c.getInterfaces();
                        if (Arrays.asList(theInterfaces).contains(CreateUserAction.class)) {
                            logger.debug("interface of the action  " + c.getName() + "  find");
                            try {
                                Object obj = c.newInstance();
                                Method methodgetParams = obj.getClass().getMethod("getParams");
                                Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                                Method methodGetPriority = obj.getClass().getMethod("getPriority");
                                Integer priority = (Integer) methodGetPriority.invoke(obj);
                                if (priority.equals(Utils.MAIL_SENDING_ACCESS_PRIORITY)) {
                                    Declaration declarationDuplicate = new Declaration(declaration);
                                    declarationDuplicate.setId(Utils.ID_DECLARATION_SENDING_ACCESS);
                                    executeAddActions(obj, declarationDuplicate, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.DELAYED);
                                } else {
                                    executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.TODO);
                                }
                            } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e) {
                                logger.error("Exception occurred", e);
                            }
                        }
                    }
                    Zone selectedZone = formDeclaration.getZone();
                    Organisation orga;
                    try {
                        orga = organisationDao.findById(selectedZone.getOrgznisationId());
                    } catch (Exception e) {
                        orga = null;
                    }
                    Bureau selectedBureau = formDeclaration.getBureau();

                    //  Create Jira Ticket
                    Utils.createTicketArrivee(jiraClientConnector, declaration, selectedZone, selectedBureau, orga, actionService);

                    // send message to support
                    String sender;
                    String receiver;
                    if (CoreUtils.isEnvProd()) {
                        sender = GestusrConstants.EMAIL_SUPPORT;
                        receiver = GestusrConstants.EMAIL_SUPPORT;
                        if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "ca")) {
                            receiver = GestusrConstants.EMAIL_ARRIVE_COM_CA;
                        } else if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "fr")) {
                            receiver = GestusrConstants.EMAIL_ARRIVE_COM_FR;
                        } else if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "us")) {
                            receiver = GestusrConstants.EMAIL_ARRIVE_COM_US;
                        }
                    } else {
                        sender = GestusrConstants.EMAIL_DEV;
                        receiver = GestusrConstants.EMAIL_DEV;
                    }
                    HashMap<String, String> messageArriveeRH = Utils.generateMessageArriveeBodyToRH(declarationDataBean, jobService, zoneDao, paysDao);
                    Utils.sendEmail(sender, receiver, messageArriveeRH.get("subject"), messageArriveeRH.get("body"));
                    if (CoreUtils.isEnvProd()) {
                        Utils.sendEmail(sender, GestusrConstants.EMAIL_CDA, messageArriveeRH.get("subject"), messageArriveeRH.get("body"));
                    }
                    declaration.setState(DeclarationState.EN_COURS.toString());
                    declarationService.update(declaration);
                    logger.info("declaration#" + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());
                    logger.debug("action : validate declaration#" + declaration.getId() + "------> success");
                    return "Index";
                }
            } else {
                logger.info("action : validate declaration#" + idDeclaration + "------> failed");
                form.recordError(message.get("error_validation_declaration") + idDeclaration);
            }
        } else if (StringUtils.equals(action, removeSubmitTypeAction)) {
            if (declaration != null) {
                logger.warn("Deleting " + declaration);
                declarationService.delete(declaration);
                return "Index";
            }
        }

        return null;
    }

    /*
     * méthod to détect the button save clicked
     */
    @OnEvent(component = "saveSubmitType", value = EventConstants.SELECTED)
    void saveSubmitTypeClicked() {
        this.action = saveSubmitTypeAction;
    }

    /*
     * méthod to détect the button validate clicked
     */
    @OnEvent(component = "validateSubmitType", value = EventConstants.SELECTED)
    void validateSubmitTypeClicked() {
        this.action = validateSubmitTypeAction;
    }

    /*
     * méthod to détect the button validate clicked
     */
    @OnEvent(component = "exitSubmitType", value = EventConstants.SELECTED)
    String exitSubmitTypeClicked() {
        this.action = exitSubmitTypeAction;
        return "Index";
    }

    @OnEvent(component = "removeSubmitType", value = EventConstants.SELECTED)
    void removeSubmitTypeClicked() {
        this.action = removeSubmitTypeAction;
    }

    public FormDeclaration getFormDeclaration() {
        return formDeclaration;
    }

    public boolean actionEtatCanBeForced(Action action) {
        return (action != null && StringUtils.equals(action.getEtat(), Actionstate.ERROR.toString()));
    }

    public boolean declarationEtatCanBeForced(Declaration declaration) {
        return (declaration != null && !DeclarationState.TRAITEE.toString().equals(declaration.getState()));
    }

    Object onActionFromForceToDoneManually(long declarationId, long actionId) {
        Action action = actionService.findById(actionId);
        if (action == null) {
            logger.error("No action found for id " + actionId);
            return null;
        }
        action.setMessage("Manually processed." + (StringUtils.isNotBlank(action.getMessage()) ? " Was: " + action.getMessage() : ""));
        action.setEtat(Actionstate.DONE.toString());
        Date now = new Date();
        action.setDateTraitement(now);
        actionService.update(action);
        logger.info("action with id " + actionId + " was updated: state=" + action.getEtat() + ", message=" + action.getMessage());

        Declaration declaration = declarationService.findById(declarationId);
        if (declaration != null) {
            List<Action> unfinishedActions = actionService.findUnfinishedActionsOfDeclaration(declaration);
            if (unfinishedActions != null && unfinishedActions.isEmpty()) {
                declaration.setState(DeclarationState.TRAITEE.toString());
                declaration.setDateTraitement(now);
                declarationService.update(declaration);
                logger.info("Declaration#" + declarationId + " has now no unfinished action => set etat to " + declaration.getState());
            }
        }

        return this;
    }

    Object onActionFromForceDeclarationToDoneManually(long declarationId) {
        Date now = new Date();
        Declaration declaration = declarationService.findById(declarationId);
        if (declaration != null) {
            List<Action> unfinishedActions = actionService.findUnfinishedActionsOfDeclaration(declaration);
            if (unfinishedActions != null && !unfinishedActions.isEmpty()) {
                for (Action action : unfinishedActions) {
                    action.setMessage("Manually processed." + (StringUtils.isNotBlank(action.getMessage()) ? " Was: " + action.getMessage() : ""));
                    action.setEtat(Actionstate.DONE.toString());
                    action.setDateTraitement(now);
                    actionService.update(action);
                    logger.info("Action with id " + action.getId() + " was updated: state=" + action.getEtat() + ", message=" + action.getMessage());
                }
            }
            declaration.setState(DeclarationState.TRAITEE.toString());
            declaration.setDateTraitement(now);
            declarationService.update(declaration);
            logger.info("Declaration#" + declarationId + " has now no unfinished action => set etat to " + declaration.getState());
        } else {
            logger.error("No declaration found for id " + idDeclaration);
            return null;
        }

        return this;
    }


    public boolean isEditFlag() {
        return editFlag;
    }

    public void setEditFlag(boolean editFlag) {
        this.editFlag = editFlag;
    }

    public void setIdDeclaration(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
    }

    public Long getIdDeclaration() {
        return idDeclaration;
    }

    public boolean isDepart() {
        return dateDepartLinkeo != null;
    }

    public boolean isShowRemplacant() {
        return uidResponsableOrRemplacant != null && formDeclaration.getSelectedJob() != null &&
                (Utils.isAnyOf(formDeclaration.getSelectedJob().getJobName(), "DIRCOM_HOME", "DIRCOM_OFFICE", "DIRCOM_FRANCE"));
    }

    private Declaration declaration;

    public Declaration getDeclaration() {
        if (declaration == null) {
            declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        }
        return declaration;
    }

    @Property
    private Action actionOfDeclaration;

    public List<Action> getActions(Declaration declaration) {
        return actionService.findAllActionsOfDeclaration(declaration);
    }


    @CleanupRender
    void cleanupRender() {
        loginExists = false;
        uidExists = false;
        uidLinkeo = null;
        loginLinkeo = null;
        hasError = false;
        dateDepartLinkeoNew = null;
    }

    public boolean isServiceDeclaration(String service) {
        return service.equalsIgnoreCase(Utils.SERVICE_DECLARATION);
    }

    public String getServiceRedirectionUrl(String service, String value) {
        String urlToRedirect = null;
        if (!service.isEmpty() && !value.isEmpty()) {
            switch (service.toLowerCase()) {
                case Utils.SERVICE_LDAP:
                    urlToRedirect = String.format(LDAP_URLBASE, value);
                    break;
                case Utils.SERVICE_JIRA:
                    urlToRedirect = String.format(JIRA_URL_PROFILE, value);
                    break;
                case Utils.SERVICE_OPTIMAIL:
                    urlToRedirect = String.format(OPTIMAIL_URLBASE, value);
                    break;
                case Utils.SERVICE_CRM_COMMERCIAL:
                    urlToRedirect = String.format(COMMERCIAL_USER_PAGE, value);
                    break;
                case Utils.SERVICE_CRM_USER:
                    urlToRedirect = String.format(CRM_USER_PAGE, value);
                    break;
            }
        }
        return urlToRedirect;
    }

    @OnEvent(component = "updateDepartureDate", value = EventConstants.SELECTED)
    public void updateDepartureDateCliked() {
        Declaration declarationToUpdate = getDeclaration();
        if (dateDepartLinkeoNew == null || declarationToUpdate == null || declarationToUpdate.getId() == null
                || !StringUtils.equalsIgnoreCase(declarationToUpdate.getState(), DeclarationState.EN_COURS.toString()))
            return;
        logger.info("Update date of departure linkeo of declaration #" + declarationToUpdate.getId() + " => " + dateDepartLinkeoNew);
        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        if (declarationDataBean == null)
            return;
        try {
            Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
            List<Action> actions = actionService.findAllActionsOfDeclaration(declaration);
            declarationDataBean.setDateLeavingLinkeo(dateDepartLinkeoNew);
            for (Action action : actions) {
                if (action.getEtat().equals(Actionstate.DONE))
                    return;
                JSONObject jsonObject = JSONObject.fromObject(action.getDonnees());
                Date dateLeavingLinkeo = getDataBeanDateLeavingLinkeo(jsonObject);
                if (dateLeavingLinkeo != null) {
                    jsonObject.remove(declarationDataBeanDateLeavingLinkeo);
                    jsonObject.put(declarationDataBeanDateLeavingLinkeo, Utils.DATE_FMT.format(dateDepartLinkeoNew));
                    action.setDonnees(jsonObject.toString());
                }
                action.setEtat(Actionstate.DELAYED.toString());
            }
            String jsonDecDataBean = gson.toJson(declarationDataBean);
            declaration.setDonnees(jsonDecDataBean);
            declarationService.save(declaration);
            actionService.saveOrUpdateAll(actions);
            logger.info("Departure date has been updated");
        } catch (Exception exc) {
            logger.error("Error when updating the departure date ", exc);
        }
    }

}
