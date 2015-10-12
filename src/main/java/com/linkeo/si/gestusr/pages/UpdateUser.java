package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 08/09/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.MailFinTraitementUpdateEnvoi;
import com.linkeo.si.gestusr.actions.UpdateUserAction;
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
import java.util.List;
import java.util.Set;

public class UpdateUser extends AbstractPage {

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

    @SessionState
    private boolean editFlag;

    @Inject
    protected PeopleDao peopleDao;

    void setupRender() {
        if (userUID != null) {
            editFlag = true;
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

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        DeclarationDataBean oldDeclarationDataBean = formDeclaration.getOldDeclarationDataBean();
        List<String> updatedParameters = new ArrayList<String>();
        if (declarationDataBean.getLastName() != null && !declarationDataBean.getLastName().equals(oldDeclarationDataBean.getLastName())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanLastName);
        }
        if (declarationDataBean.getFirstName() != null && !declarationDataBean.getFirstName().equals(oldDeclarationDataBean.getFirstName())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanfirstName);
        }
        if (declarationDataBean.getPersonalMail() != null && !declarationDataBean.getPersonalMail().equals(oldDeclarationDataBean.getPersonalMail())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanPersonalMail);
        }
        if (declarationDataBean.getAddress() != null && !declarationDataBean.getAddress().equals(oldDeclarationDataBean.getAddress())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanAddress);
        }
        if (declarationDataBean.getCity() != null && !declarationDataBean.getCity().equals(oldDeclarationDataBean.getCity())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanCity);
        }
        if (declarationDataBean.getZip() != null && !declarationDataBean.getZip().equals(oldDeclarationDataBean.getZip())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanZip);
        }
        if (declarationDataBean.getJob() != null && !declarationDataBean.getJob().equals(oldDeclarationDataBean.getJob())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanJob);
            updatedParameters.add(GestusrConstants.declarationDataBeanOldJob);
        }
        if (declarationDataBean.getZone() != null && !declarationDataBean.getZone().equals(oldDeclarationDataBean.getZone())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanZone);
        }
        if ((declarationDataBean.getIdCDS() == null && oldDeclarationDataBean.getIdCDS() != null) ||
                (declarationDataBean.getIdCDS() != null && !declarationDataBean.getIdCDS().equals(oldDeclarationDataBean.getIdCDS()))) {
            updatedParameters.add(GestusrConstants.declarationDataBeanIdCDS);
        }

        if (!updatedParameters.isEmpty()) {
            //Si aucun param mis à jour, rien à faire
            if (user != null) {
                Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.UPDATE.toString());
                declaration.setUidUser(user.getUid());
                declaration.setState(DeclarationState.VALIDEE.toString());
                declarationService.updateDeclaration(declaration);

                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
                logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

                Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
                Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
                for (Class<? extends AbstractAction> c : allClasses) {
                    Class[] theInterfaces = c.getInterfaces();
                    if (new ArrayList(Arrays.asList(theInterfaces)).contains(UpdateUserAction.class)) {
                        logger.debug("interface of the action  " + c.getName() + " find");
                        try {
                            Object obj = c.newInstance();
                            if(obj.getClass().equals(MailFinTraitementUpdateEnvoi.class)) {
                                //On envoie toujours un mail au support quand l'update est fait
                                Method methodgetParams = obj.getClass().getMethod("getParams");
                                Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                                Method methodGetPriority = obj.getClass().getMethod("getPriority");
                                executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.TODO);
                            }
                            else {
                            Method methodgetParams = obj.getClass().getMethod("getParams");
                            Object results = methodgetParams.invoke(obj);
                            if (results instanceof String[]) {
                                String[] array = (String[]) results;
                                List<String> strings = Arrays.asList(array);
                                for (String param : updatedParameters) {
                                    //Si la methode getParam de l'action contient au moins un des param modifiées, on ajoute l'action
                                    if (strings.contains(param)) {
                                        Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                                        Method methodGetPriority = obj.getClass().getMethod("getPriority");
                                        executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.TODO);
                                        break;
                                    }
                                }
                            }
                            }
                        } catch (InstantiationException | NoSuchMethodException | InvocationTargetException | IllegalAccessException | NoSuchFieldException e) {
                            logger.error("Exception occurred", e);
                        }
                    }
                }
                declaration.setState(DeclarationState.EN_COURS.toString());
                declarationService.updateDeclaration(declaration);
                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());

                logger.debug("action : validate delaration with id " + declaration.getId() + "------> success");
            }
        }
        return "Index";
    }

    @OnEvent(component = "searchSubmitType", value = EventConstants.SELECTED)
    UpdateUser searchSubmitTypeClicked() {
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

