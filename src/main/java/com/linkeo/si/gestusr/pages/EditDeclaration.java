package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.CrmUtilisateurDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.*;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.PersistenceConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.corelib.components.TextField;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import javax.rmi.CORBA.Util;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class EditDeclaration extends AbstractPage {

    private static final String saveSubmitTypeAction = "saveSubmitType";
    private static final String validateSubmitTypeAction = "validateSubmitType";
    private static final String exitSubmitTypeAction = "exitSubmitType";
    private String action;

    @Persist(PersistenceConstants.FLASH)
    private Long idDeclaration;

    @Component(id = "saveSubmitType")
    private Submit saveSubmitType;

    @Component(id = "validateSubmitType")
    private Submit validateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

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
    private CrmUtilisateurDao crmUtilisateurDao;

    @Property
    private Date dateDepartLinkeo;

    @Property
    private String uidResponsableOrRemplacant;

    @Component(id = "linkeoEmailPrefixe")
    private TextField linkeoEmailPrefixeField;

    @Persist
    private String linkeoEmailPrefixe;

    @Component(id = "linkeoUIDPrefixe")
    private TextField linkeoUIDPrefixeField;

    @Persist
    private String linkeoUIDPrefixe;

    @Component(id = "linkeoLoginPrefixe")
    private TextField llinkeoLoginPrefixeField;
    @Persist
    private String linkeoLoginPrefixe;

    @Persist
    private boolean emailExist;

    @Persist
    private boolean UIDExist;

    @Persist
    private boolean LoginExist;

    @Property
    @Persist
    private boolean createExistingUser;

    @Persist
    private boolean existingUser;

    @Persist
    private String uid;

    @Persist
    private boolean hasError;

    void setupRender() {
        if (!editFlagExists) {
            throw new IllegalStateException("Direct access to this page is not allowed. Please go to index page first.");
        }
        if (currentUser != null) {
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    void onActivate() {
        logger.info("Initialisation de la page editDeclaration for declaration with id " + idDeclaration);
        Declaration declaration = null;
        if (idDeclaration != null) {
            declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
            if (declaration != null) {
                formDeclaration.setDonneesDeclaration(declaration.getDonnees());
                if (declaration.getType().equals(TypeDeclaration.UPDATE.toString())) {
                    //Update ou départ
                    currentUser = peopleDao.findByUid(declaration.getUidUser());
                }
                Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();
                DeclarationDataBean declarationDataBean = gson.fromJson(declaration.getDonnees(), DeclarationDataBean.class);
                dateDepartLinkeo = declarationDataBean.getDateLeavingLinkeo();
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
        onActivate();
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
        String jsonDecDataBean = gson.toJson(declarationDataBean);

        if (StringUtils.equals(action, saveSubmitTypeAction)) {
            if (declaration != null) {
                declaration.setDonnees(jsonDecDataBean);
                declarationService.update(declaration);
                logger.info("update of table delaration with id " + declaration.getId() + "------> Success");
            } else {
                logger.info("update of table delaration with id " + idDeclaration + "------> failed");
            }
        } else if (StringUtils.equals(action, validateSubmitTypeAction)) {
            if (declaration != null) {
                String mailLinkeoGenerated = Utils.generateMailLinkeo(declarationDataBean.getFirstName(), declarationDataBean.getLastName());
                String uidGenerated = Utils.generateUid(declarationDataBean.getFirstName(), declarationDataBean.getLastName());
                String loginGenerated = Utils.generateLogin(declarationDataBean.getFirstName(), declarationDataBean.getLastName());

                declarationDataBean.setLinkeoMail(getLinkeoEmailPrefixe() != null ? getLinkeoEmailPrefixe() : mailLinkeoGenerated);
                declarationDataBean.setUidUser(getLinkeoUIDPrefixe() != null ? getLinkeoUIDPrefixe() : uidGenerated);
                declarationDataBean.setLoginLinkeo(getLinkeoLoginPrefixe() != null ? getLinkeoLoginPrefixe() : loginGenerated);

                jsonDecDataBean = gson.toJson(declarationDataBean);
                declaration.setDonnees(jsonDecDataBean);
                declarationService.update(declaration);
                logger.info("update of table delaration with id " + declaration.getId() + "------> Success");

                setLoginExist(Utils.existlogin(declarationService, declarationDataBean.getLoginLinkeo()));
                setEmailExist(Utils.existMail(declarationService, declarationDataBean.getLinkeoMail()));
                setUIDExist(Utils.existUID(declarationService, peopleDao, declaration.getUidUser()));
                String checkUser = Utils.existUserLinkeo(declarationService, crmUtilisateurDao, declarationDataBean.getFirstName(), declarationDataBean.getLastName());
                setExistingUser(checkUser != null && !createExistingUser);

                if (isLoginExist()) {
                    setLinkeoLoginPrefixe(Utils.generateLoginLinkeoSuffix(declarationService, declarationDataBean.getFirstName(), declarationDataBean.getLastName()));
                }

                if (isEmailExist()) {
                    setLinkeoEmailPrefixe(Utils.generateMailLinkeoSuffix(declarationService, declarationDataBean.getFirstName(), declarationDataBean.getLastName()));
                }

                if (isUIDExist()) {
                    setLinkeoUIDPrefixe(Utils.generateUIDLinkeoSuffix(declarationService, peopleDao, declarationDataBean.getFirstName(), declarationDataBean.getLastName()));
                }

                setHasError(isExistingUser() || isLoginExist() || isEmailExist() || isUIDExist());

                if (!isHasError()) {
                    declaration.setUidUser(declarationDataBean.getUidUser());
                    declaration.setState(DeclarationState.VALIDEE.toString());
                    declarationService.update(declaration);
                    logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
                    logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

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
                                executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.TODO);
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

                    // send message to RH
                    String sender;
                    String receiver;
                    if (CoreUtils.isEnvProd()) {
                        sender = GestusrConstants.EMAIL_SUPPORT;
                        receiver = GestusrConstants.EMAIL_RH;
                    } else {
                        sender = GestusrConstants.EMAIL_DEV;
                        receiver = GestusrConstants.EMAIL_DEV;
                    }
                    String subject = GestusrConstants.MESSAGE_SUBJECT_ARRIVEE;
                    String message = Utils.generateMessageArriveeBodyToRH(declarationDataBean, zoneDao, bureauDao);
                    Utils.sendEmail(sender, receiver, subject, message);
                    if (CoreUtils.isEnvProd()) {
                        Utils.sendEmail(sender, GestusrConstants.EMAIL_CDA, subject, message);
                    }
                    declaration.setState(DeclarationState.EN_COURS.toString());
                    declarationService.update(declaration);
                    logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());
                    logger.debug("action : validate delaration with id " + declaration.getId() + "------> success");
                    return "Index";
                }
            } else {
                logger.info("action : validate delaration with id " + idDeclaration + "------> failed");
                form.recordError("Erreur lors de la validation de la déclaration " + idDeclaration);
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
                logger.info("Declaration with id " + declarationId + " has now no unfinished action => set etat to " + declaration.getState());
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
            logger.info("Declaration with id " + declarationId + " has now no unfinished action => set etat to " + declaration.getState());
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
        return uidResponsableOrRemplacant != null &&
                (formDeclaration.getSelectedJob() == JobsList.DIRCOM_HOME || formDeclaration.getSelectedJob() == JobsList.DIRCOM_OFFICE || formDeclaration.getSelectedJob() == JobsList.DIRCOM_FRANCE);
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

    public String getLinkeoEmailPrefixe() {
        return linkeoEmailPrefixe;
    }

    public void setLinkeoEmailPrefixe(String linkeoEmailPrefixe) {
        this.linkeoEmailPrefixe = linkeoEmailPrefixe;
    }

    @CleanupRender
    void cleanupRender() {
        setLinkeoEmailPrefixe(null);
        setEmailExist(false);
        setUIDExist(false);
        setExistingUser(false);
        setLoginExist(false);
        setUid(null);
        setHasError(false);
    }

    public boolean isEmailExist() {
        return emailExist;
    }

    public void setEmailExist(boolean emailExist) {
        this.emailExist = emailExist;
    }

    public boolean isExistingUser() {
        return existingUser;
    }

    public void setExistingUser(boolean existingUser) {
        this.existingUser = existingUser;
    }

    public boolean isUIDExist() {
        return UIDExist;
    }

    public void setUIDExist(boolean UIDExist) {
        this.UIDExist = UIDExist;
    }

    public String getLinkeoUIDPrefixe() {
        return linkeoUIDPrefixe;
    }

    public void setLinkeoUIDPrefixe(String linkeoUIDPrefixe) {
        this.linkeoUIDPrefixe = linkeoUIDPrefixe;
    }

    public boolean isLoginExist() {
        return LoginExist;
    }

    public void setLoginExist(boolean loginExist) {
        LoginExist = loginExist;
    }

    public String getLinkeoLoginPrefixe() {
        return linkeoLoginPrefixe;
    }

    public void setLinkeoLoginPrefixe(String linkeoLoginPrefixe) {
        this.linkeoLoginPrefixe = linkeoLoginPrefixe;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public boolean isHasError() {
        return hasError;
    }

    public void setHasError(boolean hasError) {
        this.hasError = hasError;
    }
}
