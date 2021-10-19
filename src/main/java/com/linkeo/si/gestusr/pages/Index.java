package com.linkeo.si.gestusr.pages;


/**
 * Created by wfarhat on 06/05/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.commons.utils.Pair;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Action;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ActionService;
import com.linkeo.si.gestusr.services.DeclarationService;
import com.linkeo.si.gestusr.services.security.SecurityService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.utils.date.DateUtils;
import net.sf.json.JSONObject;
import org.apache.commons.beanutils.BeanComparator;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections.ComparatorUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.PropertyConduit;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.beaneditor.BeanModel;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.apache.tapestry5.services.BeanModelSource;
import org.apache.tapestry5.services.Response;
import org.apache.tapestry5.services.ajax.AjaxResponseRenderer;
import org.quartz.Scheduler;
import org.quartz.SchedulerException;
import org.slf4j.Logger;

import java.lang.annotation.Annotation;
import java.util.*;

import static com.linkeo.si.gestusr.utils.JsonDataBeanUtils.*;

/**
 * Start page of application testTapestry.
 */

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class Index {

    @Inject
    private PeopleDao pdao;

    @Inject
    private DeclarationService declarationService;

    @Inject
    private ActionService actionService;

    @Inject
    private SecurityService securityService;

    @Inject
    private Logger logger;

    @Property
    private Declaration declaration;

    @Property
    private boolean editFlag;

    @Inject
    private Response response;

    public Index() {
    }

    @Inject
    private BeanModelSource beanModelSource;

    @Inject
    private Messages messages;

    @InjectPage
    private EditDeclaration editDeclaration;

    @Component
    private Form selectDeclarationForm;

    @Component(id = "selectAllSubmit")
    private Submit selectAllSubmit;

    @Component(id = "unselectAllSubmit")
    private Submit unselectAllSubmit;

    @Component(id = "removeAllSelected")
    private Submit removeAllSelected;

    private HashMap<Long, Boolean> selectedDeclarationMap;

    @InjectComponent
    private org.apache.tapestry5.corelib.components.Zone gridZone;

    @Inject
    protected AjaxResponseRenderer ajaxResponseRenderer;

    public BeanModel<Declaration> getDeclarationTraitedModel() {

        if (isUserUpdate()) {
            return getDeclarationModelForUpdate();
        } else {
            return getDeclarationModel();
        }
    }

    public List<Declaration> getListTraitedDeclarations() {
        List<Declaration> declarations;
        if (securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            declarations = declarationService.getDeclarationsOfLastMonth(TypeDeclaration.CREATE, DeclarationState.TRAITEE);
            declarations.addAll(declarationService.getDeclarationsOfLastMonth(TypeDeclaration.UPDATE, DeclarationState.TRAITEE));
        } else {
            declarations = declarationService.getDeclarationsOfLastMonth(TypeDeclaration.CREATE, DeclarationState.TRAITEE,
                    securityService.getUserID());
        }
        Collections.sort(declarations, ComparatorUtils.reversedComparator(new BeanComparator("dateTraitement")));
        return declarations;
    }

    public BeanModel<Declaration> getDeclarationInProgressdModel() {
        if (isUserUpdate()) {
            return getDeclarationModelForUpdate();
        } else {
            return getDeclarationModel();
        }
    }

    public BeanModel<Declaration> getDeclarationInProgressAndBlockedModel() {
        return getBlockedDeclarationModel();
    }

    public List<Declaration> getListDeclarationsInProgress() {

        List<Declaration> declarations;
        if (securityService.isUserInRole("ROLE_CAN_VALIDATE")) {
            declarations = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS);
            declarations.addAll(declarationService.getDeclarations(TypeDeclaration.UPDATE, DeclarationState.EN_COURS));
        } else {
            declarations = declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.EN_COURS,
                    securityService.getUserID(), null);
            declarations.addAll(declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.A_VALIDER,
                    securityService.getUserID(), null));
        }
        Collections.sort(declarations, ComparatorUtils.reversedComparator(new BeanComparator("dateCreation")));
        return declarations;
    }

    public List<Declaration> getListDeclarationsInProgressAndBlocked() {
        List<Declaration> list = getListDeclarationsInProgress();
        List<Declaration> declarations = new ArrayList<>(list.size());
        declarations.addAll(list);

        Iterator<Declaration> it = declarations.iterator();
        while (it.hasNext()) {
            Declaration d = it.next();
            Long nb = actionService.countByQuery("" +
                    "from Action " +
                    "where dateDebut < '" + DateUtils.formatDate(DateUtils.addDays(DateUtils.truncate(new Date(), Calendar.DATE), -1), "yyyy-MM-dd") + "' " +
                    "and etat = 'ERROR' " +
                    "and idDeclaration = " + d.getId());
            if (nb < 1) {
                it.remove();
            }
        }
        return declarations;
    }


    public BeanModel<Declaration> getDeclarationForValidationModel() {
        return getDeclarationModel();
    }


    public List<Declaration> getListDeclarationForValidation() {
        return declarationService.getDeclarations(TypeDeclaration.CREATE, DeclarationState.A_VALIDER);
    }

    private BeanModel<Declaration> getDeclarationModel() {

        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.add(GestusrConstants.selection, null);
        gridDataBeanForValidationModel.include(GestusrConstants.selection, GestusrConstants.declarationUidCreateur,
                GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.declarationDateTraitement, GestusrConstants.action);

        return gridDataBeanForValidationModel;
    }

    private BeanModel<Declaration> getDeclarationModelForUpdate() {

        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.include(GestusrConstants.declarationUidCreateur,
                GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation, GestusrConstants.declarationDateTraitement,
                GestusrConstants.declarationJiraTicket, GestusrConstants.declarationType, GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }

    Pair<String,Date> retrieveActionBlocked(Declaration declaration) {
        List<Action> actions = actionService.findUnfinishedActionsOfDeclaration(declaration);
        String actionClass = null;
        Date actionDate = null;
        if (actions != null && ! actions.isEmpty()) {
            for (Action action : actions) {
                if (StringUtils.equals(action.getEtat(), Actionstate.ERROR.toString())) {
                    actionClass = StringUtils.removeStart(action.getType(), "com.linkeo.si.gestusr.actions.");
                    actionDate = action.getDateDebut();
                    break;
                }
            }
        }
        return new Pair<>(actionClass, actionDate);
    }

    private BeanModel<Declaration> getBlockedDeclarationModel() {
        BeanModel<Declaration> gridDataBeanForValidationModel = beanModelSource.createDisplayModel(Declaration.class, messages);
        gridDataBeanForValidationModel.add(GestusrConstants.userFisrAndLastName, null);
        gridDataBeanForValidationModel.add(GestusrConstants.action, null);
        gridDataBeanForValidationModel.add("actionBloquee", new PropertyConduit() {
            @Override
            public Object get(Object instance) {
                return retrieveActionBlocked((Declaration)instance).getPair1();
            }

            @Override
            public void set(Object instance, Object value) {
                throw new RuntimeException("Unable to set property 'actionBloquee' for Declaration");
            }

            @Override
            public Class getPropertyType() {
                return String.class;
            }

            @Override
            public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
                return null;
            }
        });
        gridDataBeanForValidationModel.add("dateBloquee", new PropertyConduit() {
            @Override
            public Object get(Object instance) {
                return retrieveActionBlocked((Declaration)instance).getPair2();
            }

            @Override
            public void set(Object instance, Object value) {
                throw new RuntimeException("Unable to set property 'dateBloquee' for Declaration");
            }

            @Override
            public Class getPropertyType() {
                return Date.class;
            }

            @Override
            public <T extends Annotation> T getAnnotation(Class<T> annotationClass) {
                return null;
            }
        });
        gridDataBeanForValidationModel.include(GestusrConstants.declarationUidCreateur,
                GestusrConstants.userFisrAndLastName, GestusrConstants.declarationDateCreation,
                GestusrConstants.declarationJiraTicket, GestusrConstants.declarationType, "actionBloquee", "dateBloquee", GestusrConstants.action);
        return gridDataBeanForValidationModel;
    }


    public boolean isAddDeclaration(Declaration declaration) {
        return Utils.isAddDeclaration(declaration);
    }

    public boolean isDepartDeclaration(Declaration declaration) {
        return Utils.isDepartDeclaration(declaration);
    }

    public String getFirstAndLastNameOfCrator(String uid) {
        People p = null;
        try {
            p = pdao.findByUid(uid);
        } catch (Exception e) {
            logger.info("Error when extraction uid");
        }
        String ret = "";
        if (p != null) {
            ret = p.getFirstName() != null ? (p.getFirstName() + " ") : "";
            ret = p.getLastName() != null ? ret + p.getLastName() : ret;
        }
        return ret;
    }

    /*
     * extract firstName and llastName of user created or to crate
     */
    public String getFirstAndLastNameOfUser(String donnees) {
        JSONObject jsonObject = JSONObject.fromObject(donnees);
        String ret = "";
        if (jsonObject != null) {
            ret = getDataBeanFullName(jsonObject);
        }
        return ret;
    }

    public String getUrlTicket(String key) {
        return GestusrConstants.JIRA_URL_TICKET + key;
    }

    public boolean isUserValidate() {
        return securityService.isUserInRole("ROLE_CAN_VALIDATE");
    }

    public boolean isUserUpdate() {
        return securityService.isUserInRole("ROLE_CAN_UPDATE");
    }

    public String getTabPaneforTab2() {

        boolean canValidate = securityService.isUserInRole("ROLE_CAN_VALIDATE");
        if (canValidate) {
            return "tab-pane";
        } else {
            return "tab-pane active";
        }
    }

    Object onActionFromViewInProgressDeclaration(long id) {
        return viewDeclaration(id, false);
    }

    Object onActionFromViewInProgressAndBlockedDeclaration(long id) {
        return viewDeclaration(id, false);
    }

    Object onActionFromViewTraitedDeclaration(long id) {
        return viewDeclaration(id, false);
    }

    Object onActionFromEditToValidateDeclaration(long id) {
        return viewDeclaration(id, true);
    }

    @OnEvent(component = "removeAllSelected", value = EventConstants.SELECTED)
    void removeAllSelectedClicked() {
        if (selectedDeclarationMap.isEmpty())
            return;
        for (Map.Entry<Long, Boolean> entry : selectedDeclarationMap.entrySet()) {
            if (entry.getValue() && entry.getKey() != null) {
                Declaration declaration = declarationService.findById(entry.getKey());
                if (declaration != null) {
                    logger.warn("Deleting declaration with #id " + declaration.getId());
                    declarationService.delete(declaration);
                }
            }
        }
        ajaxResponseRenderer.addRender(gridZone);
    }

    private Object viewDeclaration(long id, boolean canEdit) {
        editDeclaration.setIdDeclaration(id);
        editDeclaration.setEditFlag(canEdit);
        return editDeclaration;
    }


    @Inject
    private Scheduler quartzScheduler;

    public void onFireJobsNow() {
        try {
            if (!quartzScheduler.isStarted() || quartzScheduler.isShutdown() || quartzScheduler.isInStandbyMode()) {
                logger.debug("Scheduler is not available. Ignoring request.");
                return;
            }
        } catch (SchedulerException e) {
            logger.error("Error when accessing QuartzScheduler state", e);
            return;
        }

        for (String name : Arrays.asList("runCheckDelayedActions", "runModifyState", "runExecuteAction")) {
            try {
                quartzScheduler.triggerJobWithVolatileTrigger(name, null);
                logger.debug("Fire job " + name);
            } catch (SchedulerException e) {
                logger.error("Error with job " + name, e);
            }
        }
    }

    public boolean isSelectDeclaration() {
        return declaration != null && !selectedDeclarationMap.isEmpty() && selectedDeclarationMap.get(declaration.getId());
    }

    public void setSelectDeclaration(boolean select) {
        selectedDeclarationMap.put(declaration.getId(), select);
    }

    @OnEvent(component = "unselectAllSubmit", value = EventConstants.SELECTED)
    void unselectAllSubmitClicked() {
        selectedDeclarationMap.clear();
        ajaxResponseRenderer.addRender(gridZone);
    }

    @OnEvent(component = "selectAllSubmit", value = EventConstants.SELECTED)
    void selectAllSubmitClicked() {
        List<Declaration> listDeclarationForValidation = getListDeclarationForValidation();
        if (CollectionUtils.isEmpty(listDeclarationForValidation))
            return;
        for (Declaration declaration : getListDeclarationForValidation()) {
            if (declaration != null) {
                selectedDeclarationMap.put(declaration.getId(), true);
            }
        }
        ajaxResponseRenderer.addRender(gridZone);
    }

    void onActivate() {
        selectedDeclarationMap = new HashMap<>();
    }

    public boolean isDeclarationFound() {
        return CollectionUtils.isNotEmpty(getListDeclarationForValidation());
    }
}
