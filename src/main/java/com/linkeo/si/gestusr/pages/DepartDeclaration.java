package com.linkeo.si.gestusr.pages;

/**
 * Created by tvillard on 08/09/2015.
 */

import com.linkeo.si.commons.directory.People;
import com.linkeo.si.gestusr.actions.AbstractAction;
import com.linkeo.si.gestusr.actions.DepartUserAction;
import com.linkeo.si.gestusr.hibernate.apc.dao.CommercialDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.OrganisationDao;
import com.linkeo.si.gestusr.hibernate.apc.dao.PaysDao;
import com.linkeo.si.gestusr.hibernate.apc.entities.Bureau;
import com.linkeo.si.gestusr.hibernate.apc.entities.Commercial;
import com.linkeo.si.gestusr.hibernate.apc.entities.Organisation;
import com.linkeo.si.gestusr.hibernate.apc.entities.Zone;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Declaration;
import com.linkeo.si.gestusr.hibernate.gestusrEntities.Job;
import com.linkeo.si.gestusr.services.JobService;
import com.linkeo.si.gestusr.utils.*;
import com.linkeo.si.utils.date.DateUtils;
import org.apache.commons.lang.StringUtils;
import org.apache.tapestry5.EventConstants;
import org.apache.tapestry5.annotations.*;
import org.apache.tapestry5.corelib.components.Form;
import org.apache.tapestry5.corelib.components.Submit;
import org.apache.tapestry5.hibernate.annotations.CommitAfter;
import org.apache.tapestry5.ioc.Messages;
import org.apache.tapestry5.ioc.annotations.Inject;
import org.reflections.Reflections;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

@Import(stylesheet = {"context:css/js.css", "context:mybootstrap/css/bootstrap.css", "context:mybootstrap/css/bootstrap-responsive.css"}, library = {"context:mybootstrap/js/bootstrap.js"})
public class DepartDeclaration extends AbstractPage {

    @Component(id = "updateUserForm")
    private Form updateForm;

    @Component(id = "searchUserForm")
    private Form searchForm;

    @Component(id = "searchSubmitType")
    private Submit searchSubmitType;

    @Component(id = "updateSubmitType")
    private Submit updateSubmitType;

    @Component(id = "exitSubmitType2")
    private Submit exitSubmitType2;

    @Component
    private FormDeclaration formDeclaration;

    @Property
    private Date dateDepartLinkeo;

    @Property
    private String uidResponsableOrRemplacant;

    @Property
    private boolean mailRedirection;

    @Inject
    protected OrganisationDao organisationDao;

    @Inject
    private CommercialDao commercialDao;

    @Inject
    private JobService jobService;

    @SessionState
    private Boolean editFlag;
    private boolean editFlagExists;

    @Inject
    private Messages messages;

    @Inject
    private PaysDao paysDao;

    void setupRender() {
        if (currentUser != null) {
            //Pas d'edition dans une declaration de depart
            editFlag = false;
            formDeclaration.setDepartFlag(true);
            formDeclaration.setUpdateFlag(true);
            formDeclaration.setUser(currentUser);
        }
    }

    String onPassivate() {
        return searchText;
    }

    void onActivate(String searchText) {
        this.searchText = searchText;
        foundUsers = searchUsers(searchText);
        if (foundUsers.size() == 1) {
            currentUser = foundUsers.get(0);
            if (Utils.getJobFromIntituleOrMemberLdap(jobService, getUserJob(currentUser)) == null) {
                //Le job n'est pas géré, on ne permet pas la modification
                currentUser = null;
            }
            foundUsers.clear();
        }
        else if (foundUsers.size() > 1) {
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

        if (currentUser != null) {
            DeclarationDataBean declarationDataBean = formDeclaration.getDeclarationDataBean();
            declarationDataBean.setDateLeavingLinkeo(dateDepartLinkeo);
            logger.debug("DateLeavingLinkeo set to " + dateDepartLinkeo + " => " + DateUtils.formatDate(dateDepartLinkeo));
            declarationDataBean.setDescription("404");
            declarationDataBean.setPassword(null);
            declarationDataBean.setMailRedirection(mailRedirection);
            if (uidResponsableOrRemplacant == null) {
                uidResponsableOrRemplacant = findResponsableUid(currentUser.getUid(), jobService.findByName(declarationDataBean.getJob()));
            }
            declarationDataBean.setUidResponsableOrRemplacant(uidResponsableOrRemplacant);
            Declaration declaration = createDeclaration(declarationDataBean, TypeDeclaration.UPDATE.toString());

            Zone selectedZone = formDeclaration.getZone();
            Organisation orga;
            try {
                orga = organisationDao.findById(selectedZone.getOrgznisationId());
            } catch (Exception e) {
                orga = null;
            }

            Bureau selectedBureau = formDeclaration.getSelectedBureau();

            //  Create Jira Ticket
            Utils.createTicketDepart(jiraClientConnector, declaration, selectedZone, selectedBureau, orga, actionService);
            declaration.setId(declaration.getId());
            declaration.setUidUser(declarationDataBean.getUid());
            declaration.setState(DeclarationState.VALIDEE.toString());
            declarationService.update(declaration);

            logger.info("declaration#" + declaration.getId() + " passed to " + DeclarationState.VALIDEE.toString());
            logger.info("action : update of table declaration#" + declaration.getId() + "------> Success");

            Reflections reflections = new Reflections(GestusrConstants.basePackageAction);
            Set<Class<? extends AbstractAction>> allClasses = reflections.getSubTypesOf(AbstractAction.class);
            for (Class<? extends AbstractAction> c : allClasses) {
                Class[] theInterfaces = c.getInterfaces();
                if (Arrays.asList(theInterfaces).contains(DepartUserAction.class)) {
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
            declarationService.update(declaration);
            logger.info("declaration#" + declaration.getId() + " passed to " + DeclarationState.EN_COURS.toString());

            logger.debug("action : validate declaration#" + declaration.getId() + "------> success");

            // send message to support
            String sender;
            String receiver;
            if (CoreUtils.isEnvProd()) {
                sender = GestusrConstants.EMAIL_SUPPORT;
                receiver = GestusrConstants.EMAIL_SUPPORT;
                if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "ca")) {
                    receiver = GestusrConstants.EMAIL_DEPART_COM_CA;
                } else if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "fr")) {
                    receiver = GestusrConstants.EMAIL_DEPART_COM_FR;
                } else if (StringUtils.equalsIgnoreCase(declarationDataBean.getPays(), "us")) {
                    receiver = GestusrConstants.EMAIL_DEPART_COM_US;
                }
            } else {
                sender = GestusrConstants.EMAIL_SUPPORT;
                receiver = GestusrConstants.EMAIL_DEV;
            }
            String langueCommunication = Utils.getLangueCommunicationPays(paysDao, declarationDataBean.getPays());
            String infoCommercial =  StringUtils.equalsIgnoreCase("FR",langueCommunication)?"(Télévendeur(euse))":"(Telemarketer)";
            Commercial commercial = commercialDao.findByUidCommercial(currentUser.getUid());
            Bureau selectBureau = (commercial!=null)?bureauDao.findById(commercial.getBureau()):selectedBureau;
            String bureau = (selectBureau!=null)?selectBureau.getNomBureau():infoCommercial;
            String infoMessage = (commercial!=null)?StringUtils.equalsIgnoreCase("FR",langueCommunication)?" rattaché à l'agence "+bureau:" attached to the agency "+bureau:"";
            HashMap<String, String> messageDepart = Utils.generateMessageDepartBodyToSupport(langueCommunication, declarationDataBean.getFirstName(), declarationDataBean.getLastName(),infoMessage, declarationDataBean.getDateLeavingLinkeo());
            Utils.sendEmail(sender, receiver, messageDepart.get("subject"), messageDepart.get("body"));
            if (CoreUtils.isEnvProd()) {
                Utils.sendEmail(sender, GestusrConstants.EMAIL_CDA, messageDepart.get("subject"), messageDepart.get("body"));
            } else {
                Utils.sendEmail(sender, GestusrConstants.EMAIL_DEV, messageDepart.get("subject"), messageDepart.get("body"));
            }
        }
        return "Index";
    }

    @OnEvent(component = "searchSubmitType", value = EventConstants.SELECTED)
    DepartDeclaration searchSubmitTypeClicked() {
        return this;
    }

    @OnEvent(value = "action", component = "exitSubmitType")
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

        if (dateDepartLinkeo != null) {
            Date limit = DateUtils.addYears(new Date(), -1);
            if (dateDepartLinkeo.before(limit)) {
                updateForm.recordError(messages.get("error_departure_date"));
            }
        }

        if (currentUser != null) {
            List<Declaration> declarations = declarationService.findByProperty("uidUser", currentUser.getUid());
            for (Declaration declaration : declarations) {
                if (Utils.isDepartDeclaration(declaration)) {
                    updateForm.recordError( messages.get("error_departure_user") + declaration.getUidCreateur());
                    break;
                }
            }
        }

        if (uidResponsableOrRemplacant != null) {
            People remplacant = Utils.ldapGetPeopleByUid(peopleDao, uidResponsableOrRemplacant);
            if (remplacant == null || (remplacant != null && !remplacant.isActive())) {
                updateForm.recordError(messages.format("error_uid_substitute", uidResponsableOrRemplacant));
            }
        }
    }

    List<String> onProvideCompletionsFromSearchUser(String partial) {
        List<String> names = new ArrayList<>();
        if (partial.length() > 1) {
            List<People> people = searchService.searchPeople(partial);
            for (People p : people) {
                Job job = jobService.findByLdapId(getUserJob(p));
                if (job == null) {
                    job = jobService.findByJobMemberLdap(getUserJob(p));
                }
                if(job != null){
                    //On ne propose que les uid dont le job est géré
                    names.add(p.getUid());
                }
            }
            Collections.sort(names);
        }
        return names;
    }

    private String findResponsableUid(String uid, Job userJob) {
//TODO Code Specifique Commercial : à modifier pour rechercher un responsable de qqun qui n'est pas un commercial
        List<Commercial> commercials = commercialDao.findByProperty("uidCommercial", uid);
        if (commercials.size() == 1) {
            Commercial commercial = commercials.get(0);
            if (commercial.getCds() != null) {
                Commercial cds = commercialDao.findById(commercial.getCds());
                return cds.getUidCommercial();
            }
            return findResponsable(userJob, commercial.getZone());
        }

        return null;
    }

    private String findResponsable(Job userJob, Integer zone) {
        if (userJob == null)
            return null;
        Job jobAbove = jobService.getJobAbove(userJob);
        Integer idRole = null;
        if (jobAbove != null) {
            idRole = jobAbove.getIdRole();
        }
        List<Commercial> responsables = commercialDao.findByRoleAndZone(idRole, zone);
        if (!responsables.isEmpty()) {
            return responsables.get(0).getUidCommercial();
        } else if (jobAbove != null) {
            //Pas de responsable sur le job courant, on recherche au dessus dans la hierarchie
            findResponsable(jobAbove, zone);
        }

        return null;
    }

    public boolean isDirCom() {
        return Utils.isAnyOf(formDeclaration.getSelectedJob().getJobName(), "DIRCOM_HOME", "DIRCOM_OFFICE", "DIRCOM_FRANCE");
    }

    List<String> onProvideCompletionsFromUidResponsableOrRemplacant(String partial) {
        List<String> names = new ArrayList<>();
        if (partial.length() > 1) {
            List<People> people = searchService.searchPeople(partial);
            Job selectedJob = jobService.findByLdapId(getUserJob(currentUser));
            for (People p : people) {
                Job job = jobService.findByLdapId(getUserJob(p));
                if (job == selectedJob) {
                    //On autorise en remplaçant que quelqu'un qui a le même job
                    names.add(p.getUid());
                }
            }
            Collections.sort(names);
        }
        return names;
    }
}

