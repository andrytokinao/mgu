package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 08/09/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.DepartUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.*;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.Property;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;

public class DepartDeclaration extends AbstractPage {

    @Component(id = "updateUserForm")
    private Form updateForm;

    @Component(id = "searchUserForm")
    private Form searchForm;

    @Property
    private People user;

    @Component(id = "searchSubmitType")
    private Submit searchSubmitType;

    @Component(id = "updateSubmitType")
    private Submit updateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

    @Component(id = "exitSubmitType2")
    private Submit exitSubmitType2;

    @Property
    private String userUID;

    @Component
    private FormDeclaration formDeclaration;

    @Inject
    protected PeopleDao peopleDao;

    @Property
    private Date dateDepartLinkeo;

    @Inject
    protected OrganisationDao organisationDao;

    @SessionState
    private boolean editFlag;

    void setupRender() {
        if (userUID != null) {
            //Pas d'edition dans une declaration de depart
            editFlag = false;
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(user);
        }
    }

    String onPassivate() {
        return userUID;
    }

    void onActivate(String userUID) {
        this.userUID = userUID;
        if (userUID != null) {
            try {
                user = peopleDao.findByUid(userUID);
            } catch (Exception e) {
            }
        }
    }


    @CommitAfter
    public String onSuccess() {

        if (user != null) {
            DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
            declarationDataBean.setDateLeavingLinkeo(dateDepartLinkeo);
            declarationDataBean.setDescription("404");
            declarationDataBean.setPassword(null);
            Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.UPDATE.toString());

            Zone selectedZone = formDeclaration.getZone();
            Organisation orga;
            try {
                orga = organisationDao.findById(selectedZone.getOrgznisationId());
            }
            catch (Exception e) {
                orga = null;
            }

            //  Create Jira Ticket
            Utils.createTicketDepart(declaration, selectedZone, orga, actionService);

            declaration.setUidUser(user.getUid());
            declaration.setState(DeclarationState.VALIDEE.toString());
            declarationService.updateDeclaration(declaration);

            logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
            logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

            Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
            Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
            for (Class<? extends AbstractAction> c : allClasses) {
                Class[] theInterfaces = c.getInterfaces();
                if (new ArrayList(Arrays.asList(theInterfaces)).contains(DepartUserAction.class)) {
                    logger.debug("interface of the action  " + c.getName() + " find");
                    try {
                        Object obj = c.newInstance();
                        Method methodgetParams = obj.getClass().getMethod("getParams");
                        Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                        Method methodGetPriority = obj.getClass().getMethod("getPriority");
                        executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.DELAYED);
                    } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e) {
                        logger.error("Exception occurred", e);
                    }
                }
            }
            declaration.setState(DeclarationState.EN_COURS.toString());
            declarationService.updateDeclaration(declaration);
            logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());

            logger.debug("action : validate delaration with id " + declaration.getId() + "------> success");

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
            String subject = GestusrConstants.MESSAGE_RH_SUBJECT_DEPART;
            String message = Utils.generateMessageDepartBodyToRH(declarationDataBean.getFirstName(),
                    declarationDataBean.getLastName(), declarationDataBean.getDateLeavingLinkeo());
            Utils.sendEmail(sender, receiver, subject, message);
        }
        return "Index";
    }

    @OnEvent(component = "searchSubmitType", value = EventConstants.SELECTED)
    DepartDeclaration searchSubmitTypeClicked() {
        return this;
    }

    @OnEvent(component = "exitSubmitType", value = EventConstants.SELECTED)
    String exitSubmitTypeClicked() {
        return "Index";
    }

    @OnEvent(component = "exitSubmitType2", value = EventConstants.SELECTED)
    String exitSubmitType2Clicked() {
        updateForm.clearErrors();
        return "Index";
    }

    public boolean isUserFound() {
        return user != null && user.isActive();
    }

    public void onValidateFromUpdateUserForm() {
        formDeclaration.validateForm(updateForm);
    }

    public boolean isUserNotFound() {
        return (userUID != null && user == null) ||
                (user != null && !user.isActive());
    }
}

