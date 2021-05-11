package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 08/09/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.MailFinTraitementUpdateEnvoi;
import com.linkeo.si.gestusr.actions.UpdateUserAction;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.services.ClientXmlRpcOptimail;
import com.linkeo.si.gestusr.utils.*;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.Import;
import org.apache.tapestry5.annotations.OnEvent;
import org.apache.tapestry5.annotations.SessionState;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class UpdateUser extends AbstractPage {

    @Component(id = "updateUserForm")
    private Form updateForm;

    @Component(id = "searchUserForm")
    private Form searchForm;

    @Component(id = "searchSubmitType")
    private Submit searchSubmitType;

    @Component(id = "updateSubmitType")
    private Submit updateSubmitType;

    @Component(id = "exitSubmitType")
    private Submit exitSubmitType;

    @Component(id = "exitSubmitType2")
    private Submit exitSubmitType2;

    @Component
    private FormDeclaration formDeclaration;

    @SessionState
    private Boolean editFlag;
    private boolean editFlagExists;

    void setupRender() {
        if (currentUser != null) {
            editFlag = true;
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    String onPassivate() {
        return searchText;
    }

    void onActivate(String searchText) {
        this.searchText = searchText;
        foundUsers = searchUser(this.searchText);
        if (foundUsers.size() == 1) {
            currentUser = foundUsers.get(0);
            if (JobsList.getJobByLdapId(getUserJob(currentUser)) == null) {
                //Le job n'est pas géré, on ne permet pas la modification
                currentUser = null;
            }
            foundUsers.clear();
        } else if (foundUsers.size() > 1) {
            Collections.sort(foundUsers, new Comparator<People>() {
                @Override
                public int compare(People o1, People o2) {
                    return o1.getLastName().compareTo(o2.getLastName());
                }
            });
        }
    }

    @CommitAfter
    public String onSuccess() {

        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        DeclarationDataBean oldDeclarationDataBean = formDeclaration.getOldDeclarationDataBean();
        ClientXmlRpcOptimail rpcOptimail = new ClientXmlRpcOptimail();
        Boolean updateLoginMailLinkeo = false;

        List<String> updatedParameters = new ArrayList<>();
        if (declarationDataBean.getLastName() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getLastName(), oldDeclarationDataBean.getLastName())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanLastName);
        }
        if (declarationDataBean.getFirstName() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getFirstName(), oldDeclarationDataBean.getFirstName())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanfirstName);
        }
        if (declarationDataBean.getPersonalMail() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getPersonalMail(), oldDeclarationDataBean.getPersonalMail())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanPersonalMail);
        }
        if (declarationDataBean.getAddress() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getAddress(), oldDeclarationDataBean.getAddress())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanAddress);
        }
        if (declarationDataBean.getCity() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getCity(), oldDeclarationDataBean.getCity())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanCity);
        }
        if (declarationDataBean.getZip() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getZip(), oldDeclarationDataBean.getZip())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanZip);
        }
        if (declarationDataBean.getJob() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getJob(), oldDeclarationDataBean.getJob())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanJob);
            updatedParameters.add(GestusrConstants.declarationDataBeanOldJob);
        }
        if (declarationDataBean.getZone() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getZone(), oldDeclarationDataBean.getZone())) {
            updatedParameters.add(GestusrConstants.declarationDataBeanZone);
        }
        if ((declarationDataBean.getIdCDS() == null && oldDeclarationDataBean.getIdCDS() != null) ||
                (declarationDataBean.getIdCDS() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getIdCDS(), oldDeclarationDataBean.getIdCDS()))) {
            updatedParameters.add(GestusrConstants.declarationDataBeanIdCDS);
        }
        if ((declarationDataBean.getBureau() == null && oldDeclarationDataBean.getBureau()!= null) ||
                (declarationDataBean.getBureau() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getBureau(), oldDeclarationDataBean.getBureau()))) {
            updatedParameters.add(GestusrConstants.declarationDataBeanIdBureau);
        }
        if (declarationDataBean.getTelLinkeo() != null && !declarationDataBean.getTelLinkeo().isEmpty() && !declarationDataBean.getTelLinkeo().equals("null")) {
            if ((declarationDataBean.getTelLinkeo() == null && oldDeclarationDataBean.getTelLinkeo() != null) ||
                    (declarationDataBean.getTelLinkeo() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getTelLinkeo(), oldDeclarationDataBean.getTelLinkeo()))) {
                updatedParameters.add(GestusrConstants.declarationDataBeanTelLinkeo);
            }
        }

        if (declarationDataBean.getLoginLinkeo() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getLoginLinkeo(), oldDeclarationDataBean.getLoginLinkeo())) {
            String mail = rpcOptimail.getIdUserByLogin(declarationDataBean.getLoginLinkeo(), "address");
            if (mail != null) {
                declarationDataBean.setLinkeoMail(mail);
                updateLoginMailLinkeo = true;
            } else {
                updateForm.recordError("Le login pour cet utilisateur n'existe pas");
            }
        }

        if (declarationDataBean.getLinkeoMail() != null && !StringUtils.equalsIgnoreCase(declarationDataBean.getLinkeoMail(), oldDeclarationDataBean.getLinkeoMail())) {
            String login = rpcOptimail.getIdUserByEmail(declarationDataBean.getLinkeoMail(), "login");
            if (login != null) {
                declarationDataBean.setLoginLinkeo(login);
                updateLoginMailLinkeo = true;
            } else {
                updateForm.recordError("Le mail pour cet utilisateur n'existe pas");
            }
        }

        if (updateLoginMailLinkeo) {
            updatedParameters.add(GestusrConstants.declarationDataBeanLoginLinkeo);
            updatedParameters.add(GestusrConstants.declarationDataBeanLinkeoMail);
        }

        if (!updatedParameters.isEmpty()) {
            //Si aucun param mis à jour, rien à faire
            if (currentUser != null) {
                Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.UPDATE.toString());
                declaration.setUidUser(currentUser.getUid());
                declaration.setState(DeclarationState.VALIDEE.toString());
                declarationService.update(declaration);

                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
                logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

                Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
                Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
                for (Class<? extends AbstractAction> c : allClasses) {
                    Class[] theInterfaces = c.getInterfaces();
                    if (Arrays.asList(theInterfaces).contains(UpdateUserAction.class)) {
                        logger.debug("interface of the action  " + c.getName() + " find");
                        try {
                            Object obj = c.newInstance();
                            if (obj.getClass().equals(MailFinTraitementUpdateEnvoi.class)) {
                                //On envoie toujours un mail au support quand l'update est fait
                                Method methodgetParams = obj.getClass().getMethod("getParams");
                                Method methodBuildJsonData = obj.getClass().getMethod("buildJsonData", String[].class, String.class);
                                Method methodGetPriority = obj.getClass().getMethod("getPriority");
                                executeAddActions(obj, declaration, methodBuildJsonData, methodGetPriority, methodgetParams, Actionstate.TODO);
                            } else {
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
                declarationService.update(declaration);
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

    public void onValidateFromUpdateUserForm() {
        formDeclaration.validateForm(updateForm);
    }

    List<String> onProvideCompletionsFromSearchUser(String partial) {
        List<String> names = new ArrayList<>();
        if (partial.length() > 1) {
            List<People> people = searchService.searchPeople(partial);
            for (People p : people) {
                JobsList job = JobsList.getJobByLdapId(getUserJob(p));
                if (job != null) {
                    //On ne propose que les uid dont le job est géré
                    names.add(p.getUid());
                }
            }
            Collections.sort(names);
        }
        return names;
    }
}

