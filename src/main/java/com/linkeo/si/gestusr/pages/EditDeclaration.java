package com.linkeo.si.gestusr.pages;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.linkeo.si.commons.directory.PeopleDao;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.CreateUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.utils.*;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.Component;
import org.apache.tapestry5.annotations.OnEvent;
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
import java.util.Set;

public class EditDeclaration extends AbstractPage {

    private static final String saveSubmitTypeAction = "saveSubmitType";
    private static final String validateSubmitTypeAction = "validateSubmitType";
    private static final String exitSubmitTypeAction = "exitSubmitType";
    private String action;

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

    @Inject
    protected PeopleDao peopleDao;

    @SessionState
    private boolean editFlag;

    @Inject
    protected OrganisationDao organisationDao;

    void onActivate(Long idDeclaration, boolean editFlag) {
        logger.info("Initialisation de la page editDeclaration");
        this.idDeclaration = idDeclaration;
        declarationService.clear();
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        if (declaration != null) {
            formDeclaration.setDonneesDeclaration(declaration.getDonnees());
        }
        this.editFlag = editFlag;
    }

    Long onPassivate() {
        return idDeclaration;
    }

    void onActivate(Long idDeclaration) {
        this.idDeclaration = idDeclaration;
    }

    void onValidateFromEditDeclarationsform() {

//			 if(StringUtils.equals(action, saveSubmitTypeAction)){
//	        	 /*
//	        	  todo
//	              * validation fields after clicked save
//	              */
//
//				 if (declarationDataBean.getFirstName()==null){
//
//			            form.recordError(firstNameFild,"First Name is required.");
//					}
//
//	         } else
        if (StringUtils.equals(action, validateSubmitTypeAction)) {
                 /*
                   * todo
	              * validation of fields  after clicked validate
	              */

//            if (formDeclaration.getDeclarationDataBean().getLdapId() == null) {
//                form.recordError(jobs, "job is required");
//            } else {
            // }
        }
        formDeclaration.validateForm(form);
        if (!form.getHasErrors() || StringUtils.equals(action, exitSubmitTypeAction)) {
            form.clearErrors();
        }
    }


    @CommitAfter
    String onSuccess() {
        Gson gson = new GsonBuilder().serializeNulls().setDateFormat("yyyy-MM-dd'T'HH:mm:ssz").create();

        declarationService.clear();
        Declaration declaration = declarationService.findDeclarationByIdCreate(idDeclaration);
        DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
        declarationDataBean.setLinkeoMail(Utils.generateMailLinkeo(peopleDao, declarationDataBean.getFirstName(),
                declarationDataBean.getLastName()));
        String jsonDecDataBean = gson.toJson(declarationDataBean);

        if (StringUtils.equals(action, saveSubmitTypeAction)) {

            if (declaration != null) {
                declaration.setDonnees(jsonDecDataBean);
                declarationService.updateDeclaration(declaration);
                logger.info("update of table delaration with id " + declaration.getId() + "------> Success");
                Utils.updateDescriptionOfTicket(declaration, actionService);
            } else {
                logger.info("update of table delaration with id " + idDeclaration + "------> failed");
            }


        } else if (StringUtils.equals(action, validateSubmitTypeAction)) {

            if (declaration != null) {
                declaration.setDonnees(jsonDecDataBean);
                declaration.setState(DeclarationState.VALIDEE.toString());
                declarationService.updateDeclaration(declaration);
                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
                logger.info("action : update of table delaration with id " + declaration.getId() + "------> Success");

                Utils.updateDescriptionOfTicket(declaration, actionService);

                Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
                Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
                for (Class<? extends AbstractAction> c : allClasses) {
                    Class[] theInterfaces = c.getInterfaces();
                    if (new ArrayList(Arrays.asList(theInterfaces)).contains(CreateUserAction.class)) {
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
                //  Create Jira Ticket
                Utils.createTicketArrivee(declaration, selectedZone, orga, actionService);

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
                String subject = GestusrConstants.MESSAGE_RH_SUBJECT_ARRIVEE;
                String message = Utils.generateMessageArriveeBodyToRH(declarationDataBean);
                Utils.sendEmail(sender, receiver, subject, message);

                declaration.setState(DeclarationState.EN_COURS.toString());
                declarationService.updateDeclaration(declaration);
                logger.info("delaration with id " + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());

                logger.debug("action : validate delaration with id " + declaration.getId() + "------> success");
            } else {
                logger.info("action : validate delaration with id " + declaration.getId() + "------> failed");
            }
        }
        return "Index";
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

    public boolean isEditFlag() {
        return editFlag;
    }
}
